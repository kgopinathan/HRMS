import { useEffect, useState } from "react";
import LoginPage from "./pages/LoginPage.js";
import EmployeeDashboard from "./pages/EmployeeDashboard.js";
import HrDashboard from "./pages/HrDashboard.js";
function App() {

    const [isValid, setIsValid] = useState(null);

    const token = localStorage.getItem("token");
    const role = localStorage.getItem("role");

    useEffect(() => {

        const validateToken = async () => {

            if (!token) {
                setIsValid(false);
                return;
            }

            try {
                const res = await fetch("http://localhost:8080/auth/validate", {
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                });

                if (res.ok) {
                    setIsValid(true);
                } else {
                    throw new Error();
                }

            } catch (err) {
               
                localStorage.clear();
                setIsValid(false);
            }
        };

        validateToken();

    }, [token]);

    if (isValid === null) return <p>Loading...</p>;

    if (!isValid) return <LoginPage />;

    if (role === "HR") return <HrDashboard />;

    return <EmployeeDashboard />;
}


export default App;