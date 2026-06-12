import { api } from "./client";

// --- Subjects ---
export const listSubjects = () => api.get("/subjects").then((r) => r.data);
export const createSubject = (title, description) =>
  api.post("/subjects", { title, description }).then((r) => r.data);
export const updateSubject = (id, title, description) =>
  api.put(`/subjects/${id}`, { title, description }).then((r) => r.data);
export const deleteSubject = (id) => api.delete(`/subjects/${id}`);

// --- Topics ---
export const listTopics = (subjectId) =>
  api.get("/topics", { params: { subjectId } }).then((r) => r.data);
export const createTopic = (subjectId, title, orderIndex = 0) =>
  api.post("/topics", { subjectId, title, orderIndex }).then((r) => r.data);
export const deleteTopic = (id) => api.delete(`/topics/${id}`);

// --- Content items ---
export const listContentItems = (topicId) =>
  api.get("/content-items", { params: { topicId } }).then((r) => r.data);
export const getContentItem = (id) => api.get(`/content-items/${id}`).then((r) => r.data);
export const createContentItem = (payload) =>
  api.post("/content-items", payload).then((r) => r.data);
export const updateContentItem = (id, payload) =>
  api.put(`/content-items/${id}`, payload).then((r) => r.data);
export const deleteContentItem = (id) => api.delete(`/content-items/${id}`);
