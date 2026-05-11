import { get, post, put, del } from '../request';
import type { ApiResponse, Category, CategoryDTO, PageResult } from '../../types';

export interface CategoryTree extends Category {
  children?: CategoryTree[];
}

export const getCategoryList = (): Promise<ApiResponse<Category[]>> => {
  return get('/categories');
};

export const getCategoryTree = (): Promise<ApiResponse<CategoryTree[]>> => {
  return get('/categories/tree');
};

export const getCategoryById = (id: number): Promise<ApiResponse<Category>> => {
  return get(`/categories/${id}`);
};

export const getCategoryBySlug = (slug: string): Promise<ApiResponse<Category>> => {
  return get(`/categories/${slug}`);
};

export const createCategory = (data: CategoryDTO): Promise<ApiResponse<Category>> => {
  return post('/categories', data);
};

export const updateCategory = (id: number, data: CategoryDTO): Promise<ApiResponse<Category>> => {
  return put(`/categories/${id}`, data);
};

export const deleteCategory = (id: number): Promise<ApiResponse<null>> => {
  return del(`/categories/${id}`);
};

export const getCategoriesWithArticleCount = (): Promise<ApiResponse<Array<Category & { articleCount: number }>>> => {
  return get('/categories/with-count');
};

export const sortCategories = (ids: number[]): Promise<ApiResponse<null>> => {
  return put('/categories/sort', { ids });
};
