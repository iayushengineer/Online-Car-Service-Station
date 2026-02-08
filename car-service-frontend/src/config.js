/**
 * Backend API base URL.
 * - Default: http://localhost:8080 (works when backend runs on host or is published on 8080)
 * - Set REACT_APP_API_URL at build time to override (e.g. in Docker or production)
 */
export const API_BASE_URL =
  process.env.REACT_APP_API_URL || "http://localhost:8080";

export const API_URL = `${API_BASE_URL}/api`;
