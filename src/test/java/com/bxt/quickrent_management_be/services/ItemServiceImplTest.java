package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.ItemAvailability;
import com.bxt.quickrent_management_be.dto.enums.ItemCondition;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.dto.response.ItemResponse;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.ItemMapper;
import com.bxt.quickrent_management_be.repositories.CategoryRepository;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.repositories.ItemSpecification;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.impl.ItemServiceImpl;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock private ItemRepository itemRepository;
    @Mock private UserRepository userRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private ItemImageService itemImageService;
    @Mock private ItemMapper itemMapper;

    @InjectMocks
    private ItemServiceImpl itemService;

    @Test
    void addItem_shouldThrowCategoryNotFound_whenCategoryMissing() {
        User owner = new User();
        owner.setId(1L);
        ItemRequest req = new ItemRequest();
        req.setCategoryId(99L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.addItem(req, null, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.CATEGORY_NOT_FOUND);
    }

    @Test
    void addItem_shouldThrowInvalidRequest_whenConditionStatusEnumInvalid() {
        User owner = new User();
        owner.setId(1L);
        Category category = new Category();
        category.setId(2L);
        ItemRequest req = new ItemRequest();
        req.setCategoryId(2L);
        req.setConditionStatus("BROKEN_INVALID");

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(itemMapper.toEntity(req)).thenReturn(new Item());

        assertThatThrownBy(() -> itemService.addItem(req, null, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }

    @Test
    void editItem_shouldParseValidEnumsAndSave() {
        User owner = new User();
        owner.setId(1L);
        Item existing = new Item();
        existing.setId(10L);
        existing.setOwner(owner);

        ItemRequest req = new ItemRequest();
        req.setConditionStatus("good");
        req.setAvailabilityStatus("available");
        ItemResponse expected = new ItemResponse();
        expected.setId(10L);

        when(itemRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(existing));
        when(itemRepository.save(existing)).thenReturn(existing);
        when(itemMapper.toResponse(existing)).thenReturn(expected);

        ItemResponse result = itemService.editItem(10L, req, 1L);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(existing.getConditionStatus()).isEqualTo(ItemCondition.GOOD);
        assertThat(existing.getAvailabilityStatus()).isEqualTo(ItemAvailability.AVAILABLE);
    }

    @Test
    void deleteItem_shouldSoftDeleteItem_whenOwnerMatches() {
        User owner = new User();
        owner.setId(1L);
        Item existing = new Item();
        existing.setId(10L);
        existing.setOwner(owner);
        existing.setIsActive(true);
        existing.setAvailabilityStatus(ItemAvailability.AVAILABLE);

        when(itemRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(existing));
        when(itemRepository.save(existing)).thenReturn(existing);

        itemService.deleteItem(10L, 1L);

        assertThat(existing.getIsActive()).isFalse();
        assertThat(existing.getAvailabilityStatus()).isEqualTo(ItemAvailability.UNAVAILABLE);
        assertThat(existing.getDeletedAt()).isNotNull();
        verify(itemRepository).save(existing);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void itemSpecification_shouldFilterByCategoryIdAndParsedConditionEnum() {
        ItemRequest req = new ItemRequest();
        req.setCategoryId(5L);
        req.setConditionStatus("new");

        Root<Item> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Predicate conj = mock(Predicate.class);
        Path categoryPath = mock(Path.class);
        Path categoryIdPath = mock(Path.class);
        Path conditionPath = mock(Path.class);
        Path deletedAtPath = mock(Path.class);

        when(cb.conjunction()).thenReturn(conj);
        when(root.get("deletedAt")).thenReturn(deletedAtPath);
        when(cb.isNull(deletedAtPath)).thenReturn(conj);
        when(root.get("category")).thenReturn(categoryPath);
        when(categoryPath.get("id")).thenReturn(categoryIdPath);
        when(root.get("conditionStatus")).thenReturn(conditionPath);
        when(cb.equal(any(), any(Object.class))).thenReturn(conj);
        when(cb.and(any(Predicate.class), any(Predicate.class))).thenReturn(conj);

        ItemSpecification.filterByRequest(req).toPredicate(root, query, cb);

        verify(cb).isNull(deletedAtPath);
        verify(cb).equal(categoryIdPath, 5L);
        verify(cb).equal(conditionPath, ItemCondition.NEW);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void itemSpecification_shouldThrowBusinessException_whenConditionStatusInvalid() {
        ItemRequest req = new ItemRequest();
        req.setConditionStatus("NOT_A_CONDITION");

        Root<Item> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path deletedAtPath = mock(Path.class);
        when(root.get("deletedAt")).thenReturn(deletedAtPath);

        assertThatThrownBy(() -> ItemSpecification.filterByRequest(req).toPredicate(root, query, cb))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_REQUEST);
    }
}
