import axios from 'axios'; // npm install axios
import { API_BASE_URL } from './config';

const axiosInstance = axios.create({
  baseURL: API_BASE_URL,
});

export const fetchData1 = async () => {
  try {
    const response = await axiosInstance.get('/endpoint1');
    return response.data;
  } catch (error) {
    console.error('Error fetching data1:', error);
    throw error;
  }
};

export const fetchData2 = async () => {
  try {
    const response = await axiosInstance.get('/endpoint2');
    return response.data;
  } catch (error) {
    console.error('Error fetching data2:', error);
    throw error;
  }
};

export const fetchFiles = async () => {
  try {
    const response = await axiosInstance.get('/files');
    return response.data;
  } catch (error) {
    console.error('Error fetching files:', error);
    throw error;
  }
};

export const fetchImg = async () => {
  try {
    const response = await axiosInstance.get('/img');
    return response.data;
  } catch (error) {
    console.error('Error fetching img:', error);
    throw error;
  }
};

export const fetchModels = async () => {
  try {
    const response = await axiosInstance.get('/models');
    return response.data;
  } catch (error) {
    console.error('Error fetching models:', error);
    throw error;
  }
}
