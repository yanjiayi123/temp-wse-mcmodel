import { Configuration, DefaultApi } from '../generated-api';
import { axiosInstance } from '../api';
import { API_BASE_URL } from "../config.ts";

export class ApiService {
  private api: DefaultApi;

  constructor() {
    const configuration = new Configuration({
      basePath: API_BASE_URL,
    });
    this.api = new DefaultApi(configuration, undefined, axiosInstance);
  }

  async getModels() {
    try {
      const response = await this.api.fetchModels();
      return response.data;
    } catch (error) {
      console.error('Error fetching models:', error);
      throw error;
    }
  }
}

export const apiService = new ApiService(); 