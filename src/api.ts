import axios from 'axios'; // npm install axios
import { API_BASE_URL } from './config';

const axiosInstance = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true, // 如果需要发送cookies
  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json',
  }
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
