import { useEffect, useState } from "react";
import {
    getUsers,
    getProfile,
    scheduleGoogleMeet,
    getAllGoogleMeetings,
    cancelGoogleMeet,
    updateMeetingAttendees
} from "../services/api.js";

function HrDashboard() {

    const token = localStorage.getItem("token");

    const [profile, setProfile] = useState(null);
    const [users, setUsers] = useState([]);
    const [meetings, setMeetings] = useState([]);

    const [googleMeetData, setGoogleMeetData] = useState({
        title: "", description: "", startTime: "", endTime: "",
        timeZone: "Asia/Kolkata", employeeEmails: ""
    });
    const [scheduledMeet, setScheduledMeet] = useState(null);
    const [googleMeetLoading, setGoogleMeetLoading] = useState(false);
    const [googleMeetError, setGoogleMeetError] = useState("");

    // manage employees panel state
    const [managingMeetingId, setManagingMeetingId] = useState(null);
    const [selectedEmails, setSelectedEmails] = useState([]);
    const [saveLoading, setSaveLoading] = useState(false);

    const loadProfile = async () => {
        try { setProfile(await getProfile(token)); } catch (err) { console.error(err); }
    };
    const loadUsers = async () => {
        try { setUsers(await getUsers(token)); } catch (err) { console.error(err); }
    };
    const loadMeetings = async () => {
        try { setMeetings(await getAllGoogleMeetings(token)); } catch (err) { console.error(err); }
    };

    useEffect(() => {
        loadProfile();
        loadUsers();
        loadMeetings();
    }, []);

    const handleLogout = () => { localStorage.clear(); window.location.reload(); };

    const handleScheduleGoogleMeet = async () => {
        setGoogleMeetError("");
        setScheduledMeet(null);
        if (!googleMeetData.title || !googleMeetData.startTime || !googleMeetData.endTime || !googleMeetData.employeeEmails) {
            setGoogleMeetError("Please fill all required fields including at least one employee email.");
            return;
        }
        try {
            setGoogleMeetLoading(true);
            const emailList = googleMeetData.employeeEmails.split(",").map(e => e.trim()).filter(e => e.length > 0);
            const payload = {
                title: googleMeetData.title, description: googleMeetData.description,
                startTime: googleMeetData.startTime, endTime: googleMeetData.endTime,
                timeZone: googleMeetData.timeZone, employeeEmails: emailList
            };
            const response = await scheduleGoogleMeet(token, payload);
            setScheduledMeet(response);
            await loadMeetings();
            setGoogleMeetData({ title: "", description: "", startTime: "", endTime: "", timeZone: "Asia/Kolkata", employeeEmails: "" });
        } catch (err) {
            setGoogleMeetError(err.message);
        } finally {
            setGoogleMeetLoading(false);
        }
    };

    const handleCancelMeeting = async (meetingId) => {
        if (!window.confirm("Cancel this meeting?")) return;
        try { await cancelGoogleMeet(token, meetingId); await loadMeetings(); }
        catch (err) { alert("Failed to cancel: " + err.message); }
    };

    // Open manage employees panel pre-checked with current invitees
    const openManageEmployees = (meeting) => {
        setManagingMeetingId(meeting.meetingId);
        setSelectedEmails(meeting.invitedEmployees ? [...meeting.invitedEmployees] : []);
    };

    const closeManageEmployees = () => {
        setManagingMeetingId(null);
        setSelectedEmails([]);
    };

    const toggleEmail = (email) => {
        setSelectedEmails(prev =>
            prev.includes(email) ? prev.filter(e => e !== email) : [...prev, email]
        );
    };

    const handleSaveAttendees = async () => {
        try {
            setSaveLoading(true);
            await updateMeetingAttendees(token, managingMeetingId, selectedEmails);
            await loadMeetings();
            closeManageEmployees();
        } catch (err) {
            alert("Failed to update: " + err.message);
        } finally {
            setSaveLoading(false);
        }
    };

    const formatDateTime = (dateStr) => {
        if (!dateStr) return "";
        try { return new Date(dateStr).toLocaleString("en-IN", { dateStyle: "medium", timeStyle: "short" }); }
        catch { return dateStr; }
    };

    const employees = users.filter(u => u.role !== "HR");

    return (
        <div className="container">

            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                <h2>HR Dashboard</h2>
                <button className="logout-btn" onClick={handleLogout}>Logout</button>
            </div>

          
            {profile && (
                <div className="card" style={{ marginBottom: "1.5rem" }}>
                    <h3>👤 My Profile</h3>
                    <p><b>Name:</b> {profile.name}</p>
                    <p><b>Email:</b> {profile.email}</p>
                    <p><b>Department:</b> {profile.department}</p>
                    <p><b>Role:</b> {profile.role}</p>
                </div>
            )}

            
            <div className="card google-meet-card">
                <h3>🎥 Schedule Google Meet</h3>
                <input placeholder="Meeting Title *" value={googleMeetData.title}
                    onChange={(e) => setGoogleMeetData({ ...googleMeetData, title: e.target.value })} />
                <input placeholder="Description" value={googleMeetData.description}
                    onChange={(e) => setGoogleMeetData({ ...googleMeetData, description: e.target.value })} />
                <label className="field-label">Start Date & Time *</label>
                <input type="datetime-local" value={googleMeetData.startTime}
                    onChange={(e) => setGoogleMeetData({ ...googleMeetData, startTime: e.target.value })} />
                <label className="field-label">End Date & Time *</label>
                <input type="datetime-local" value={googleMeetData.endTime}
                    onChange={(e) => setGoogleMeetData({ ...googleMeetData, endTime: e.target.value })} />
                <input placeholder="Time Zone (e.g. Asia/Kolkata)" value={googleMeetData.timeZone}
                    onChange={(e) => setGoogleMeetData({ ...googleMeetData, timeZone: e.target.value })} />
                <input placeholder="Employee Emails * (comma separated)" value={googleMeetData.employeeEmails}
                    onChange={(e) => setGoogleMeetData({ ...googleMeetData, employeeEmails: e.target.value })} />
                {googleMeetError && <p className="error-text">{googleMeetError}</p>}
                <button className="meet-btn" onClick={handleScheduleGoogleMeet} disabled={googleMeetLoading}>
                    {googleMeetLoading ? "Scheduling..." : "Schedule Google Meet"}
                </button>
                {scheduledMeet && (
                    <div className="meet-success">
                        <p> <b>Google Meet Scheduled!</b></p>
                        <p><b>Title:</b> {scheduledMeet.title}</p>
                        <p><b>Start:</b> {formatDateTime(scheduledMeet.startTime)}</p>
                        <p><b>End:</b> {formatDateTime(scheduledMeet.endTime)}</p>
                        <p><b>Invited:</b> {scheduledMeet.invitedEmployees?.join(", ")}</p>
                        <a className="link-btn meet-link" href={scheduledMeet.googleMeetLink} target="_blank" rel="noreferrer">
                             Join Google Meet
                        </a>
                        <p className="meet-note">📧 Invite email has been sent to all employees.</p>
                    </div>
                )}
            </div>

            {/* ── ALL SCHEDULED MEETINGS ── */}
            <h3> All Scheduled Meetings</h3>

            {meetings.length === 0 ? (
                <div className="card"><p>No meetings scheduled yet.</p></div>
            ) : (
                meetings.map((m) => (
                    <div className="card" key={m.meetingId}>
                        <p><b>{m.title}</b></p>
                        {m.description && <p>{m.description}</p>}
                        <p> <b>Start:</b> {formatDateTime(m.startTime)}</p>
                        <p> <b>End:</b> {formatDateTime(m.endTime)}</p>
                        {m.invitedEmployees && m.invitedEmployees.length > 0 && (
                            <p> <b>Invited:</b> {m.invitedEmployees.join(", ")}</p>
                        )}
                        {m.googleMeetLink && (
                            <a className="link-btn meet-link" href={m.googleMeetLink} target="_blank" rel="noreferrer">
                                 Join Google Meet
                            </a>
                        )}

                        <div style={{ display: "flex", gap: "8px", marginTop: "10px", flexWrap: "wrap" }}>
                            <button className="meet-btn" style={{ fontSize: "13px", padding: "6px 14px" }}
                                onClick={() => openManageEmployees(m)}>
                                 Manage Employees
                            </button>
                            <button className="delete-btn" onClick={() => handleCancelMeeting(m.meetingId)}>
                                Cancel Meeting
                            </button>
                        </div>

                       
                        {managingMeetingId === m.meetingId && (
                            <div style={{
                                marginTop: "14px", padding: "14px",
                                border: "1px solid #ddd", borderRadius: "8px",
                                background: "var(--color-background-secondary)"
                            }}>
                                <p style={{ fontWeight: "500", marginBottom: "10px" }}>
                                    Select / deselect employees for this meeting:
                                </p>

                                {employees.length === 0 ? (
                                    <p style={{ color: "var(--color-text-secondary)", fontSize: "14px" }}>
                                        No employees registered yet.
                                    </p>
                                ) : (
                                    employees.map((u) => (
                                        <label key={u.id} style={{
                                            display: "flex", alignItems: "center",
                                            gap: "10px", padding: "6px 0",
                                            cursor: "pointer", fontSize: "14px"
                                        }}>
                                            <input
                                                type="checkbox"
                                                checked={selectedEmails.includes(u.email)}
                                                onChange={() => toggleEmail(u.email)}
                                                style={{ width: "16px", height: "16px", cursor: "pointer" }}
                                            />
                                            <span>
                                                <b>{u.name}</b> — {u.email}
                                                {u.department && <span style={{ color: "var(--color-text-secondary)", marginLeft: "6px" }}>({u.department})</span>}
                                            </span>
                                        </label>
                                    ))
                                )}

                                <div style={{ display: "flex", gap: "8px", marginTop: "12px" }}>
                                    <button className="meet-btn" onClick={handleSaveAttendees} disabled={saveLoading}
                                        style={{ fontSize: "13px", padding: "6px 16px" }}>
                                        {saveLoading ? "Saving..." : "Save"}
                                    </button>
                                    <button onClick={closeManageEmployees}
                                        style={{
                                            fontSize: "13px", padding: "6px 14px",
                                            background: "none", border: "1px solid #ccc",
                                            borderRadius: "6px", cursor: "pointer",
                                            color: "var(--color-text-secondary)"
                                        }}>
                                        Cancel
                                    </button>
                                </div>
                            </div>
                        )}
                    </div>
                ))
            )}

           
            <h3>👥 All Employees</h3>
            {employees.map((u) => (
                <div className="card" key={u.id}>
                    <p><b>{u.name}</b> — {u.email}</p>
                    <p>Department: {u.department}</p>
                </div>
            ))}

        </div>
    );
}

export default HrDashboard;
