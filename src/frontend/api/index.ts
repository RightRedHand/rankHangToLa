import axios from 'axios';
import type { Image, RankProject } from '../types';

// 创建axios实例
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
  withCredentials: true
});

// 项目相关API
export const projectApi = {
  // 创建项目
  create: (project: Omit<RankProject, 'id' | 'createTime' | 'updateTime'>) => 
    api.post<number>('/project', project),
  
  // 更新项目
  update: (project: RankProject) => 
    api.put<number>(`/project/${project.id}`, project),
  
  // 删除项目
  delete: (id: number) => 
    api.delete<number>(`/project/${id}`),
  
  // 获取单个项目
  get: (id: number) => 
    api.get<RankProject>(`/project/${id}`),
  
  // 获取所有项目
  getAll: () => 
    api.get<RankProject[]>('/project')
};

// 图片相关API
export const imageApi = {
  // 上传图片
  upload: (projectId: number, files: File[]) => {
    const formData = new FormData();
    files.forEach(file => formData.append('files', file));
    return api.post<Image[]>(`/image/upload/${projectId}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },
  
  // 更新单个图片
  update: (image: Image) => 
    api.put<number>('/image', image),
  
  // 批量更新图片
  batchUpdate: (images: Image[]) => 
    api.put<number>('/image/batch', images),
  
  // 删除图片
  delete: (id: number) => 
    api.delete<number>(`/image/${id}`),
  
  // 获取项目下所有图片
  getByProjectId: (projectId: number) => 
    api.get<Image[]>(`/image/project/${projectId}`)
};

export default api;