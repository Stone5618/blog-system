import { get, post } from '../request';
import type { ApiResponse, User, LoginDTO, RegisterDTO, UpdateUserDTO, ChangePasswordDTO } from '../../types';

export interface LoginResponse {
  token: string;
  user: User;
}

export interface RegisterResponse {
  token: string;
  user: User;
}

export const login = (data: LoginDTO): Promise<ApiResponse<LoginResponse>> => {
  return post('/auth/login', data);
};

export const register = (data: RegisterDTO): Promise<ApiResponse<RegisterResponse>> => {
  return post('/auth/register', data);
};

export const logout = (): Promise<ApiResponse<null>> => {
  return post('/auth/logout');
};

export const getUserInfo = (): Promise<ApiResponse<User>> => {
  return get('/auth/userinfo');
};

export const updateUserInfo = (data: UpdateUserDTO): Promise<ApiResponse<User>> => {
  return put('/auth/userinfo', data);
};

export const changePassword = (data: ChangePasswordDTO): Promise<ApiResponse<null>> => {
  return post('/auth/change-password', data);
};

export const refreshToken = (): Promise<ApiResponse<{ token: string }>> => {
  return post('/auth/refresh-token');
};

export const sendVerifyCode = (email: string): Promise<ApiResponse<null>> => {
  return post('/auth/send-verify-code', { email });
};

export const resetPassword = (email: string, code: string, newPassword: string): Promise<ApiResponse<null>> => {
  return post('/auth/reset-password', { email, code, newPassword });
};
