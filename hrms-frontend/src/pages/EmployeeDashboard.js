import { useEffect, useState } from "react";
import { getProfile, getGoogleMeetsByEmployee } from "../services/api";

function EmployeeDashboard() {

    const token = localStorage.getItem("token");

    const [profile, setProfile] = useState(null);
    const [googleMeets, setGoogleMeets] = useState([]);

    useEffect(() => {
        const fetchData = async () => {
            
            try {
                const userData = await getProfile(token);
                setProfile(userData);

               
                if (userData && userData.email) {
                    try {
                        const googleMeetData = await getGoogleMeetsByEmployee(token, userData.email);
                        setGoogleMeets(googleMeetData);
                    } catch (err) {
                        console.error("Failed to load meetings:", err);
                    }
                }
            } catch (err) {
                console.error("Failed to load profile:", err);
            }
        };

        fetchData();
    }, [token]);

    const handleLogout = () => {
        localStorage.clear();
        window.location.reload();
    };

    const formatDateTime = (dateStr) => {
        if (!dateStr) return "";
        try {
            return new Date(dateStr).toLocaleString("en-IN", {
                dateStyle: "medium",
                timeStyle: "short"
            });
        } catch {
            return dateStr;
        }
    };

    return (
        <div className="container">

            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                <h2>Employee Dashboard</h2>
                <button className="logout-btn" onClick={handleLogout}>Logout</button>
            </div>

          
            {profile ? (
                <div className="card" style={{ marginBottom: "1.5rem" }}>
                    <h3>👤 My Profile</h3>
                    <p><b>Name:</b> {profile.name}</p>
                    <p><b>Email:</b> {profile.email}</p>
                    <p><b>Department:</b> {profile.department}</p>
                    <p><b>Role:</b> {profile.role}</p>
                </div>
            ) : (
                <div className="card" style={{ marginBottom: "1.5rem" }}>
                    <p>Loading profile...</p>
                </div>
            )}

         
            <h3> My Google Meet Invites</h3>

            {googleMeets.length === 0 ? (
                <div className="card">
                    <p>No Google Meet invites yet.</p>
                </div>
            ) : (
                googleMeets.map((m) => (
                    <div className="card google-meet-employee-card" key={m.meetingId}>

                        <div className="meet-header">
                            <span className="meet-badge">Google Meet</span>
                            <b>{m.title}</b>
                        </div>

                        {m.description && <p className="meet-desc">{m.description}</p>}

                        <div className="meet-times">
                            <p> <b>Start:</b> {formatDateTime(m.startTime)}</p>
                            <p> <b>End:</b> {formatDateTime(m.endTime)}</p>
                        </div>

                        {m.googleMeetLink ? (
                            <a className="link-btn meet-link" href={m.googleMeetLink} target="_blank" rel="noreferrer">
                                 Join Google Meet
                            </a>
                        ) : (
                            <p className="no-link">Meet link not available</p>
                        )}

                    </div>
                ))
            )}

        </div>
    );
}

export default EmployeeDashboard;
