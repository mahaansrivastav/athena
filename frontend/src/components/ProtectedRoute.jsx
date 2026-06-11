import { Navigate } from "react-router-dom";
import { isLoggedIn } from "../api/auth";

/**
 * Wraps pages that require login. If there's no token, send the user to /login.
 */
function ProtectedRoute({ children }) {
  if (!isLoggedIn()) {
    return <Navigate to="/login" replace />;
  }
  return children;
}

export default ProtectedRoute;
