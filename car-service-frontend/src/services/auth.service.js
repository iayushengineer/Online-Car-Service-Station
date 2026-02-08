import axios from "axios";
import { API_URL } from "../config";

const AUTH_API_URL = `${API_URL}/auth/`;

class AuthService {
  login(email, password) {
    return axios
      .post(AUTH_API_URL + "login", { email, password })
      .then((response) => {
        // Backend returns ApiResponse with data nested in response.data.data
        const loginData = response.data.data;
        if (loginData && loginData.token) {
          localStorage.setItem("user", JSON.stringify(loginData));
        }

        return loginData;
      });
  }

  logout() {
    localStorage.removeItem("user");
  }

  register(username, email, password, firstName, lastName, contact, address, birthDate) {
    return axios.post(AUTH_API_URL + "signup/customer", {
      firstName,
      lastName,
      email,
      password,
      contact,
      address,
      birthDate
    });
  }
}

const authService = new AuthService();
export default authService;
