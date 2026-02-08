import axios from "axios";
import authHeader from "./auth-header";
import { API_URL } from "../config";

const PACKAGE_API_URL = `${API_URL}/servicepackage`;

class PackageService {
    getPackages() {
        return axios.get(PACKAGE_API_URL + "/list", {
            headers: authHeader(),
        })
    }
    createPackage(sPackage) {
        return axios.post(PACKAGE_API_URL + "/add", sPackage, {
            headers: authHeader(),
        });
    }
    getPackageById(packageId) {
        return axios.get(PACKAGE_API_URL + '/' + packageId, {
            headers: authHeader(),
        });
    }
    updatePackage(sPackage, packageId) {
        return axios.put(PACKAGE_API_URL + '/update/' + packageId, sPackage, {
            headers: authHeader(),
        });
    }
    deletePackage(packageId) {
        return axios.delete(PACKAGE_API_URL + '/delete/' + packageId, {
            headers: authHeader(),
        });
    }
}

const packageService = new PackageService();
export default packageService;
