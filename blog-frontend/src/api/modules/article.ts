import { get, post, put, del, upload } from '../request';
import type { ApiResponse, Article, ArticleQuery, PageResult, UploadResponse, ArticleStats } from '../../types';

export interface CreateArticleDTO {
  title: string;
  content: string;
  summary?: string;
  coverImage?: string;
  categoryId: number;
  tagIds?: number[];
  status: Article['status'];
}

export interface UpdateArticleDTO extends Partial<CreateArticleDTO> {
  id: number;
}

export const getArticleList = (params?: ArticleQuery): Promise<ApiResponse<PageResult<Article>>> => {
  return get('/articles', { params });
};

export const getArticleById = (id: number): Promise<ApiResponse<Article>> => {
  return get(`/articles/${id}`);
};

export const getArticleBySlug = (slug: string): Promise<ApiResponse<Article>> => {
  return get(`/articles/slug/${slug}`);
};

export const createArticle = (data: CreateArticleDTO): Promise<ApiResponse<Article>> => {
  return post('/articles', data);
};

export const updateArticle = (data: UpdateArticleDTO): Promise<ApiResponse<Article>> => {
  return put(`/articles/${data.id}`, data);
};

export const deleteArticle = (id: number): Promise<ApiResponse<null>> => {
  return del(`/articles/${id}`);
};

export const publishArticle = (id: number): Promise<ApiResponse<Article>> => {
  return put(`/articles/${id}/publish`);
};

export const draftArticle = (id: number): Promise<ApiResponse<Article>> => {
  return put(`/articles/${id}/draft`);
};

export const likeArticle = (id: number): Promise<ApiResponse<{ likeCount: number }>> => {
  return post(`/articles/${id}/like`);
};

export const unlikeArticle = (id: number): Promise<ApiResponse<{ likeCount: number }>> => {
  return del(`/articles/${id}/like`);
};

export const getArticleStats = (): Promise<ApiResponse<ArticleStats>> => {
  return get('/articles/stats');
};

export const uploadCoverImage = (file: File): Promise<ApiResponse<UploadResponse>> => {
  const formData = new FormData();
  formData.append('file', file);
  return upload('/articles/upload-cover', formData);
};

export const getHotArticles = (limit: number = 10): Promise<ApiResponse<Article[]>> => {
  return get('/articles/hot', { params: { limit } });
};

export const getRelatedArticles = (id: number, limit: number = 5): Promise<ApiResponse<Article[]>> => {
  return get(`/articles/${id}/related`, { params: { limit } });
};
