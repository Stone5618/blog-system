export interface ApiResponse<T = unknown> {
  code: number;
  message: string;
  data: T;
}

export interface PageResult<T> {
  list: T[];
  total: number;
  page: number;
  pageSize: number;
}

export interface User {
  id: number;
  username: string;
  email: string;
  avatar?: string;
  nickname?: string;
  bio?: string;
  role: 'admin' | 'user' | 'guest';
  createdAt: string;
  updatedAt: string;
}

export interface Article {
  id: number;
  title: string;
  content: string;
  summary?: string;
  coverImage?: string;
  viewCount: number;
  likeCount: number;
  commentCount: number;
  status: 'draft' | 'published' | 'archived';
  author: User;
  category: Category;
  tags: Tag[];
  createdAt: string;
  updatedAt: string;
  publishedAt?: string;
}

export interface Category {
  id: number;
  name: string;
  slug: string;
  description?: string;
  parentId?: number;
  sort: number;
  articleCount?: number;
  createdAt: string;
  updatedAt: string;
}

export interface Tag {
  id: number;
  name: string;
  slug: string;
  color?: string;
  articleCount?: number;
  createdAt: string;
  updatedAt: string;
}

export interface Comment {
  id: number;
  content: string;
  author: User;
  article: Article;
  parentId?: number;
  replies?: Comment[];
  likeCount: number;
  status: 'pending' | 'approved' | 'rejected';
  createdAt: string;
  updatedAt: string;
}

export interface LoginDTO {
  username: string;
  password: string;
}

export interface RegisterDTO {
  username: string;
  email: string;
  password: string;
  nickname?: string;
}

export interface ArticleQuery {
  page?: number;
  pageSize?: number;
  keyword?: string;
  categoryId?: number;
  tagId?: number;
  status?: Article['status'];
  authorId?: number;
  startDate?: string;
  endDate?: string;
  sortBy?: 'createdAt' | 'viewCount' | 'likeCount';
  sortOrder?: 'asc' | 'desc';
}

export interface CategoryDTO {
  name: string;
  slug: string;
  description?: string;
  parentId?: number;
  sort?: number;
}

export interface TagDTO {
  name: string;
  slug: string;
  color?: string;
}

export interface CommentDTO {
  articleId: number;
  content: string;
  parentId?: number;
}

export interface UpdateUserDTO {
  nickname?: string;
  email?: string;
  avatar?: string;
  bio?: string;
}

export interface ChangePasswordDTO {
  oldPassword: string;
  newPassword: string;
}

export interface UploadResponse {
  url: string;
  filename: string;
  size: number;
  mimetype: string;
}

export interface ArticleStats {
  totalArticles: number;
  totalViews: number;
  totalLikes: number;
  totalComments: number;
  publishedArticles: number;
  draftArticles: number;
}
