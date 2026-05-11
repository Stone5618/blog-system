import { request } from './request'

export interface UploadResponse {
  url: string
}

export const uploadFile = async (file: File): Promise<string> => {
  const formData = new FormData()
  formData.append('file', file)
  
  const response = await request.post<UploadResponse>('/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
  
  return response.data.data
}

export const deleteFile = async (fileName: string): Promise<void> => {
  await request.delete(`/upload/${fileName}`)
}
