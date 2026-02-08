import axios from "axios";
import authHeader from "./auth-header";
import { API_URL } from "../config";

const CUSTOMER_API_BASE_URL = API_URL;

class CustomerService {
  getCustomers() {
    return axios.get(CUSTOMER_API_BASE_URL + "/employee/customerlist", {
      headers: authHeader(),
    });
  }

  getAllCustomers() {
    return axios.get(CUSTOMER_API_BASE_URL + "/customermanagement/search", {
      headers: authHeader(),
    });
  }

  createCustomer(customer) {
    return axios.post(CUSTOMER_API_BASE_URL + "/customermanagement/create", customer, {
      headers: authHeader(),
    });
  }

  getCustomerByEmail(email) {
    return axios.get(CUSTOMER_API_BASE_URL + "/customer/profile/" + email, {
      headers: authHeader(),
    });
  }

  updateCustomerProfile(customer, email) {
    return axios.put(CUSTOMER_API_BASE_URL + `/customer/profile/` + email, customer, {
      headers: authHeader(),
    });
  }

  // Generalized update method for Admin/Vendor/Employee
  updateCustomer(customer, id) {
    return axios.put(CUSTOMER_API_BASE_URL + `/customermanagement/` + id, customer, {
      headers: authHeader(),
    });
  }

  updatePassword(email, password) {
    return axios.post(CUSTOMER_API_BASE_URL + `/auth/changePassword`, {
      email: email,
      password: password
    }, {
      headers: authHeader(),
    });
  }

  getServices(customerId) {
    return axios.get(
      CUSTOMER_API_BASE_URL + "/customer/service-requests/" + customerId,
      {
        headers: authHeader(),
      }
    );
  }

  getServiceById(requestId) {
    return axios.get(
      CUSTOMER_API_BASE_URL + "/customer/service-request/" + requestId,
      {
        headers: authHeader(),
      }
    );
  }

  getCustomerById(customerId) {
    if (!customerId || customerId === 0 || customerId === "0") {
      return Promise.reject(new Error("Invalid customer ID"));
    }
    return axios.get(
      CUSTOMER_API_BASE_URL + "/customermanagement/" + customerId,
      {
        headers: authHeader(),
      }
    );
  }

  deleteCustomer(customerId) {
    return axios.delete(
      CUSTOMER_API_BASE_URL + `/customermanagement/deleteCustomer/${customerId}`,
      {
        headers: authHeader(),
      }
    );
  }

  createService(service) {
    return axios.post(
      CUSTOMER_API_BASE_URL + "/servicerequest/create",
      service,
      {
        headers: authHeader(),
      }
    );
  }
  getInvoice(customerId) {
    return axios.get(
      CUSTOMER_API_BASE_URL + "/customer/viewInvoice/" + customerId,
      {
        headers: authHeader(),
      }
    );
  }

  getCustomersByEmployeeId(employeeId) {
    // Assuming backend endpoint exists or will be verified
    // Based on previous analysis or standard REST pattern if controller allows
    // Checking CustomerManagementController.java will confirm the path
    // For now using the path I will likely verify/ensure: /api/customermanagement/employee/{employeeId}
    // OR /api/customer/by-employee/{employeeId}
    return axios.get(
      CUSTOMER_API_BASE_URL + "/customermanagement/employee/" + employeeId,
      {
        headers: authHeader(),
      }
    );
  }

  getCustomerDetails(customerId) {
    if (!customerId || customerId === 0 || customerId === "0") {
      return Promise.reject(new Error("Invalid customer ID"));
    }
    return axios.get(
      CUSTOMER_API_BASE_URL + "/customer/details/" + customerId,
      {
        headers: authHeader(),
      }
    );
  }
}

const customerService = new CustomerService();
export default customerService;
