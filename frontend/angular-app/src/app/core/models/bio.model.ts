export interface Bio {
  id: string;
  userId: string;
  content: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateBioRequest {
  userId: string;
  content: string;
}
