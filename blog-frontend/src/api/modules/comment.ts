import { get, post, put, del } from '../request';
import type { ApiResponse, Comment, CommentDTO, PageResult } from '../../types';

export interface CommentQuery {
  page?: number;
  pageSize?: number;
  articleId?: number;
  status?: Comment['status'];
  parentId?: number;
}

export const getCommentList = (params?: CommentQuery): Promise<ApiResponse<PageResult<Comment>>> => {
  return get('/comments', { params });
};

export const getCommentById = (id: number): Promise<ApiResponse<Comment>> => {
  return get(`/comments/${id}`);
};

export const getArticleComments = (articleId: number, page: number = 1, pageSize: number = 20): Promise<ApiResponse<PageResult<Comment>>> => {
  return get(`/comments/article/${articleId}`, { params: { page, pageSize } });
};

export const createComment = (data: CommentDTO): Promise<ApiResponse<Comment>> => {
  return post('/comments', data);
};

export const updateComment = (id: number, content: string): Promise<ApiResponse<Comment>> => {
  return put(`/comments/${id}`, { content });
};

export const deleteComment = (id: number): Promise<ApiResponse<null>> => {
  return del(`/comments/${id}`);
};

export const likeComment = (id: number): Promise<ApiResponse<{ likeCount: number }>> => {
  return post(`/comments/${id}/like`);
};

export const unlikeComment = (id: number): Promise<ApiResponse<{ likeCount: number }>> => {
  return del(`/comments/${id}/like`);
};

export const getCommentReplies = (parentId: number): Promise<ApiResponse<Comment[]>> => {
  return get(`/comments/${parentId}/replies`);
};

export const approveComment = (id: number): Promise<ApiResponse<Comment>> => {
  return put(`/comments/${id}/approve`);
};

export const rejectComment = (id: number): Promise<ApiResponse<Comment>> => {
  return put(`/comments/${id}/reject`);
};

export const getPendingComments = (page: number = 1, pageSize: number = 20): Promise<ApiResponse<PageResult<Comment>>> => {
  return get('/comments/pending', { params: { page, pageSize } });
};

export const getUserComments = (page: number = 1, pageSize: number = 20): Promise<ApiResponse<PageResult<Comment>>> => {
  return get('/comments/user', { params: { page, pageSize } });
};
