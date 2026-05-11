import { get, post, put, del } from '../request';
import type { ApiResponse, Tag, TagDTO } from '../../types';

export const getTagList = (): Promise<ApiResponse<Tag[]>> => {
  return get('/tags');
};

export const getTagById = (id: number): Promise<ApiResponse<Tag>> => {
  return get(`/tags/${id}`);
};

export const getTagBySlug = (slug: string): Promise<ApiResponse<Tag>> => {
  return get(`/tags/${slug}`);
};

export const createTag = (data: TagDTO): Promise<ApiResponse<Tag>> => {
  return post('/tags', data);
};

export const updateTag = (id: number, data: TagDTO): Promise<ApiResponse<Tag>> => {
  return put(`/tags/${id}`, data);
};

export const deleteTag = (id: number): Promise<ApiResponse<null>> => {
  return del(`/tags/${id}`);
};

export const getTagsWithArticleCount = (): Promise<ApiResponse<Array<Tag & { articleCount: number }>>> => {
  return get('/tags/with-count');
};

export const getPopularTags = (limit: number = 10): Promise<ApiResponse<Tag[]>> => {
  return get('/tags/popular', { params: { limit } });
};

export const searchTags = (keyword: string): Promise<ApiResponse<Tag[]>> => {
  return get('/tags/search', { params: { keyword } });
};
