import axios from "axios";
import authHeader from "./auth-header";
import { API_URL } from "../config";

const TEST_API_URL = `${API_URL}/test/`;

class UserService {
  getPublicContent() {
    return axios.get(TEST_API_URL + "all");
  }

  getUserBoard() {
    return axios.get(TEST_API_URL + "user", { headers: authHeader() });
  }

  getModeratorBoard() {
    return axios.get(TEST_API_URL + "mod", { headers: authHeader() });
  }

  getAdminBoard() {
    return axios.get(TEST_API_URL + "admin", { headers: authHeader() });
  }
}

export default new UserService();
