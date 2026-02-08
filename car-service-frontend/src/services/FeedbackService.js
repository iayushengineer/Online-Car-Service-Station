import axios from "axios";
import authHeader from "./auth-header";
import { API_URL } from "../config";

const FEEDBACK_API_BASE_URL = `${API_URL}/feedback`;

class FeedbackService {
    addFeedback(feedback) {
        return axios.post(FEEDBACK_API_BASE_URL + "/add", feedback, {
            headers: authHeader(),
        });
    }

    getAllFeedbacks() {
        return axios.get(FEEDBACK_API_BASE_URL + "/list", {
            headers: authHeader(),
        });
    }
}

const feedbackService = new FeedbackService();
export default feedbackService;
