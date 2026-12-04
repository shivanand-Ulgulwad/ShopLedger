package com.shopledger.category.controller;

import com.shopledger.category.dto.CategoryResponse;
import com.shopledger.category.dto.CreateCategoryRequest;
import com.shopledger.category.dto.UpdateCategoryRequest;
import com.shopledger.category.service.CategoryService;
import com.shopledger.common.exception.ApiException;
import com.shopledger.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
@Import(GlobalExceptionHandler.class)
@AutoConfigureMockMvc(addFilters = false)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    void shouldCreateCategorySuccessfully() throws Exception {

        // Arrange
        CategoryResponse response = new CategoryResponse(
                101L,
                "Electronics",
                "Electronic products",
                true,
                Instant.parse("2026-12-03T10:00:00Z")
        );

        when(categoryService.createCategory(
                any(CreateCategoryRequest.class)
        )).thenReturn(response);

        // Act and Assert
        mockMvc.perform(post("/api/v1/categories")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Electronics",
                                    "description": "Electronic products"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.name").value("Electronics"))
                .andExpect(jsonPath("$.description")
                        .value("Electronic products"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldGetCategoryByIdSuccessfully() throws Exception {

        CategoryResponse response = new CategoryResponse(
                101L,
                "Electronics",
                "Electronic products",
                true,
                Instant.parse("2026-12-03T10:00:00Z")
        );

        when(categoryService.getCategoryById(101L))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/categories/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.name").value("Electronics"))
                .andExpect(jsonPath("$.description").value("Electronic products"))
                .andExpect(jsonPath("$.active").value(true));

        verify(categoryService).getCategoryById(101L);
    }

    @Test
    void shouldReturn404WhenCategoryDoesNotExist() throws Exception {

        when(categoryService.getCategoryById(999L))
                .thenThrow(new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CATEGORY_NOT_FOUND",
                        "Category was not found"
                ));

        mockMvc.perform(get("/api/v1/categories/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("Category was not found"))
                .andExpect(jsonPath("$.errorCode").value("CATEGORY_NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/api/v1/categories/999"));

        verify(categoryService).getCategoryById(999L);
    }

    @Test
    void shouldRejectCategoryWhenNameIsBlank() throws Exception {

        mockMvc.perform(post("/api/v1/categories")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "name": "",
                                "description": "Electronic products"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.path").value("/api/v1/categories"));

        verify(categoryService, never())
                .createCategory(any(CreateCategoryRequest.class));
    }

    @Test
    void shouldGetCategoriesWithPaginationSuccessfully() throws Exception {

        // Arrange
        CategoryResponse response = new CategoryResponse(
                101L,
                "Electronics",
                "Electronic products",
                true,
                Instant.parse("2026-12-03T10:00:00Z")
        );

        Page<CategoryResponse> categoryPage = new PageImpl<>(
                List.of(response),
                PageRequest.of(0, 10),
                1
        );

        when(categoryService.getAllCategories(0, 10, "name", "asc", true))
                .thenReturn(categoryPage);

        // Act and Assert
        mockMvc.perform(get("/api/v1/categories")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "name")
                        .param("direction", "asc")
                        .param("activeOnly", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(101))
                .andExpect(jsonPath("$.content[0].name").value("Electronics"))
                .andExpect(jsonPath("$.content.length()").value(1));

        // Verify
        verify(categoryService)
                .getAllCategories(0, 10, "name", "asc", true);
    }

    @Test
    void shouldRejectInvalidPageNumber() throws Exception {

        mockMvc.perform(get("/api/v1/categories")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldRejectInvalidPageSize() throws Exception {
        mockMvc.perform(get("/api/v1/categories")
                        .param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"));

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldRejectPageSizeGreaterThan100() throws Exception {
        mockMvc.perform(get("/api/v1/categories")
                        .param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"));

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldRejectInvalidSortField() throws Exception {
        mockMvc.perform(get("/api/v1/categories")
                        .param("sortBy", "password"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"));

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldRejectInvalidSortDirection() throws Exception {
        mockMvc.perform(get("/api/v1/categories")
                        .param("direction", "random"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"));

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldUseDefaultPaginationParameters() throws Exception {
        CategoryResponse response = new CategoryResponse(
                101L, "Electronics", "Electronic products", true,
                Instant.parse("2026-12-03T10:00:00Z")
        );

        Page<CategoryResponse> categoryPage = new PageImpl<>(
                List.of(response),
                PageRequest.of(0, 10),
                1
        );

        when(categoryService.getAllCategories(0, 10, "name", "asc", true))
                .thenReturn(categoryPage);

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Electronics"));

        verify(categoryService)
                .getAllCategories(0, 10, "name", "asc", true);
    }

    @Test
    void shouldAcceptUppercaseSortDirection() throws Exception {
        CategoryResponse response = new CategoryResponse(
                101L, "Electronics", "Electronic products", true,
                Instant.parse("2026-12-03T10:00:00Z")
        );

        Page<CategoryResponse> categoryPage = new PageImpl<>(
                List.of(response),
                PageRequest.of(0, 10),
                1
        );

        when(categoryService.getAllCategories(0, 10, "name", "ASC", true))
                .thenReturn(categoryPage);

        mockMvc.perform(get("/api/v1/categories")
                        .param("direction", "ASC"))
                .andExpect(status().isOk());

        verify(categoryService)
                .getAllCategories(0, 10, "name", "ASC", true);
    }

    @Test
    void shouldRejectCategoryWhenNameIsMissing() throws Exception {
        mockMvc.perform(post("/api/v1/categories")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "description": "Electronic products"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.name").exists());

        verify(categoryService, never())
                .createCategory(any(CreateCategoryRequest.class));
    }

    @Test
    void shouldCreateCategoryWithoutDescription() throws Exception {
        CategoryResponse response = new CategoryResponse(
                102L, "Groceries", null, true,
                Instant.parse("2026-12-03T10:00:00Z")
        );

        when(categoryService.createCategory(any(CreateCategoryRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/categories")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Groceries"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Groceries"));

        verify(categoryService).createCategory(any(CreateCategoryRequest.class));
    }

    @Test
    void shouldPassCorrectRequestToService() throws Exception {
        CategoryResponse response = new CategoryResponse(
                103L, "Stationery", "Office supplies", true,
                Instant.parse("2026-12-03T10:00:00Z")
        );

        when(categoryService.createCategory(any(CreateCategoryRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/categories")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Stationery",
                                "description": "Office supplies"
                            }
                            """))
                .andExpect(status().isCreated());

        ArgumentCaptor<CreateCategoryRequest> captor =
                ArgumentCaptor.forClass(CreateCategoryRequest.class);

        verify(categoryService).createCategory(captor.capture());

        assertEquals("Stationery", captor.getValue().name());
        assertEquals("Office supplies", captor.getValue().description());
    }

    @Test
    void shouldUpdateCategorySuccessfully() throws Exception {
        CategoryResponse response = new CategoryResponse(
                101L,
                "Electronics",
                "Electronic devices and accessories",
                true,
                Instant.parse("2026-12-03T10:00:00Z")
        );

        when(categoryService.updateCategory(
                eq(101L),
                any(UpdateCategoryRequest.class)
        )).thenReturn(response);

        mockMvc.perform(put("/api/v1/categories/101")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Electronics",
                                "description": "Electronic devices and accessories"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.name").value("Electronics"))
                .andExpect(jsonPath("$.description")
                        .value("Electronic devices and accessories"))
                .andExpect(jsonPath("$.active").value(true));

        verify(categoryService).updateCategory(
                eq(101L),
                any(UpdateCategoryRequest.class)
        );
    }

    @Test
    void shouldPassCorrectUpdateRequestToService() throws Exception {
        CategoryResponse response = new CategoryResponse(
                101L,
                "Electronics",
                "Electronic devices",
                true,
                Instant.parse("2026-12-03T10:00:00Z")
        );

        when(categoryService.updateCategory(
                eq(101L),
                any(UpdateCategoryRequest.class)
        )).thenReturn(response);

        mockMvc.perform(put("/api/v1/categories/101")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Electronics",
                                "description": "Electronic devices"
                            }
                            """))
                .andExpect(status().isOk());

        ArgumentCaptor<UpdateCategoryRequest> captor =
                ArgumentCaptor.forClass(UpdateCategoryRequest.class);

        verify(categoryService).updateCategory(eq(101L), captor.capture());

        assertEquals("Electronics", captor.getValue().name());
        assertEquals("Electronic devices", captor.getValue().description());
    }

    @Test
    void shouldRejectUpdateWhenCategoryNameIsBlank() throws Exception {
        mockMvc.perform(put("/api/v1/categories/101")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "name": "",
                                "description": "Electronic devices"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.name").exists());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldRejectUpdateWhenCategoryNameIsMissing() throws Exception {
        mockMvc.perform(put("/api/v1/categories/101")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "description": "Electronic devices"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.name").exists());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldRejectUpdateWhenCategoryNameExceeds100Characters() throws Exception {
        String longName = "A".repeat(101);

        mockMvc.perform(put("/api/v1/categories/101")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "name": "%s",
                                "description": "Electronic devices"
                            }
                            """.formatted(longName)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.name").exists());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldRejectUpdateWhenDescriptionExceeds500Characters() throws Exception {
        String longDescription = "A".repeat(501);

        mockMvc.perform(put("/api/v1/categories/101")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Electronics",
                                "description": "%s"
                            }
                            """.formatted(longDescription)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.description").exists());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistingCategory() throws Exception {

        when(categoryService.updateCategory(
                eq(999L),
                any(UpdateCategoryRequest.class)
        )).thenThrow(new ApiException(
                HttpStatus.NOT_FOUND,
                "CATEGORY_NOT_FOUND",
                "Category was not found"
        ));

        mockMvc.perform(put("/api/v1/categories/999")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Electronics",
                                "description": "Electronic devices"
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("CATEGORY_NOT_FOUND"))
                .andExpect(jsonPath("$.detail").value("Category was not found"));

        verify(categoryService).updateCategory(
                eq(999L),
                any(UpdateCategoryRequest.class)
        );
    }

    @Test
    void shouldDeactivateCategorySuccessfully() throws Exception {
        mockMvc.perform(delete("/api/v1/categories/101"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(categoryService).deactivateCategory(101L);
    }

    @Test
    void shouldReturn404WhenDeactivatingNonExistingCategory() throws Exception {

        doThrow(new ApiException(
                HttpStatus.NOT_FOUND,
                "CATEGORY_NOT_FOUND",
                "Category was not found"
        )).when(categoryService).deactivateCategory(999L);

        mockMvc.perform(delete("/api/v1/categories/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("CATEGORY_NOT_FOUND"))
                .andExpect(jsonPath("$.detail").value("Category was not found"));

        verify(categoryService).deactivateCategory(999L);
    }

    @Test
    void shouldRejectInvalidCategoryId() throws Exception {
        mockMvc.perform(get("/api/v1/categories/abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldRejectNegativeCategoryId() throws Exception {

        mockMvc.perform(get("/api/v1/categories/-1"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldRejectZeroCategoryId() throws Exception {
        mockMvc.perform(get("/api/v1/categories/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldAllowPositiveCategoryId() throws Exception {
        CategoryResponse response = new CategoryResponse(
                1L,
                "Electronics",
                "Electronic devices",
                true,
                Instant.parse("2026-12-03T10:00:00Z")
        );

        when(categoryService.getCategoryById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Electronics"));

        verify(categoryService).getCategoryById(1L);
    }

    @Test
    void shouldRejectCategoryIdBeyondLongRange() throws Exception {
        mockMvc.perform(get("/api/v1/categories/9223372036854775808"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldReturnNotFoundWhenCategoryIdIsMissing() throws Exception {
        mockMvc.perform(get("/api/v1/categories/"))
                .andExpect(status().isNotFound());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldReturnMethodNotAllowedWhenUsingUnsupportedHttpMethod() throws Exception {
        mockMvc.perform(
                patch("/api/v1/categories/101")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Updated Category",
                                "description": "Updated description"
                            }
                            """)
        ).andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldReturnUnsupportedMediaTypeWhenContentTypeIsNotSupported() throws Exception {

        mockMvc.perform(
                post("/api/v1/categories")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Electronics")
        ).andExpect(status().isUnsupportedMediaType());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldReturnBadRequestWhenRequestBodyContainsMalformedJson() throws Exception {

        mockMvc.perform(
                post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Electronics",
                                "description":
                            """)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldReturnBadRequestWhenRequestBodyIsEmpty() throws Exception {
        mockMvc.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnUnsupportedMediaTypeWhenContentTypeIsTextPlain() throws Exception {
        mockMvc.perform(post("/api/v1/categories")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Electronics"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void shouldReturnUnsupportedMediaTypeWhenContentTypeIsMissing() throws Exception {
        mockMvc.perform(post("/api/v1/categories")
                        .content("{\"name\":\"Electronics\"}"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void shouldReturnCategoryAsJsonWhenAcceptHeaderIsApplicationJson() throws Exception {
        when(categoryService.getCategoryById(101L))
                .thenReturn(new CategoryResponse(
                        101L,
                        "Electronics",
                        "Electronic devices",
                        true,
                        Instant.parse("2026-12-03T10:00:00Z")
                ));
        mockMvc.perform(get("/api/v1/categories/101")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ));

    }

    @Test
    void shouldReturnNotAcceptableWhenAcceptHeaderRequestsXml() throws Exception {
        when(categoryService.getCategoryById(101L))
                .thenReturn(new CategoryResponse(
                        101L,
                        "Electronics",
                        "Electronic devices",
                        true,
                        Instant.parse("2026-12-03T10:00:00Z")
                ));

        mockMvc.perform(get("/api/v1/categories/101")
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isNotAcceptable());
    }
}