import { useState } from "react";
import { login } from "../services/api";
import RegisterPage from "./RegisterPage";

function LoginPage() {

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [showRegister, setShowRegister] = useState(false);
    const [loading, setLoading] = useState(false);

    const handleLogin = async (e) => {
        e.preventDefault();

        try {
            setLoading(true);

            const res = await login({ email, password });

            localStorage.setItem("token", res.token);

            const payload = JSON.parse(atob(res.token.split(".")[1]));
            localStorage.setItem("role", payload.role);

            window.location.reload();

        } catch (err) {
            alert(err.message);
        } finally {
            setLoading(false);
        }
    };

    if (showRegister) {
        return <RegisterPage />;
    }

    return (
        <div className="auth-container">

            <div className="auth-card">
                <h2>Login</h2>

                <form onSubmit={handleLogin}>
                    <input
                        type="email"
                        placeholder="Email"
                        value={email}
                        onChange={(e) => setEmail(e.target.value)}
                        required
                    />

                    <input
                        type="password"
                        placeholder="Password"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        required
                    />

                    <button type="submit" disabled={loading}>
                        {loading ? "Logging in..." : "Login"}
                    </button>
                </form>

                <p className="switch-text">
    Don't have an account?
    <span
        className="register-link"
        onClick={() => setShowRegister(true)}
    >
        Register
    </span>
</p>
            </div>

        </div>
    );
}

export default LoginPage;