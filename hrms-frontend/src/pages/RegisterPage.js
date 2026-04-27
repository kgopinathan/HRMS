import { useState } from "react";
import { register } from "../services/api";

function RegisterPage() {

    const [form, setForm] = useState({
        name: "",
        email: "",
        password: "",
        department: ""
    });

    const [loading, setLoading] = useState(false);

    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const handleRegister = async (e) => {
        e.preventDefault();

        try {
            setLoading(true);

            await register(form);

            alert("Registered successfully! Please login.");

            setForm({
                name: "",
                email: "",
                password: "",
                department: ""
            });

        } catch (err) {
            alert(err.message);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-container">

            <div className="auth-card">
                <h2>Register</h2>

                <form onSubmit={handleRegister}>
                    <input
                        name="name"
                        placeholder="Name"
                        value={form.name}
                        onChange={handleChange}
                        required
                    />

                    <input
                        name="email"
                        type="email"
                        placeholder="Email"
                        value={form.email}
                        onChange={handleChange}
                        required
                    />

                    <input
                        name="password"
                        type="password"
                        placeholder="Password"
                        value={form.password}
                        onChange={handleChange}
                        required
                    />

                    <input
                        name="department"
                        placeholder="Department"
                        value={form.department}
                        onChange={handleChange}
                        required
                    />

                    <button type="submit" disabled={loading}>
                        {loading ? "Registering..." : "Register"}
                    </button>
                </form>

                <p className="switch-text">
    Already have an account?
    <span className="register-link" onClick={() => window.location.reload()}>
        Login
    </span>
</p>

            </div>

        </div>
    );
}

export default RegisterPage;