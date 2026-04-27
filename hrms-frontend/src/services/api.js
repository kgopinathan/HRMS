const BASE_URL = "http://localhost:8080";



export const login = async (data) => {
    const res = await fetch(`${BASE_URL}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
    });
    if (!res.ok) {
        const text = await res.text();
        throw new Error(text || "Login failed");
    }
    return res.json();
};

export const register = async (data) => {
    const res = await fetch(`${BASE_URL}/auth/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
    });
    if (!res.ok) {
        const text = await res.text();
        throw new Error(text || "Registration failed");
    }
    return res.json();
};

export const getProfile = async (token) => {
    const res = await fetch(`${BASE_URL}/auth/profile`, {
        headers: { Authorization: `Bearer ${token}` }
    });
    if (!res.ok) {
        const text = await res.text();
        throw new Error(text || "Failed to fetch profile");
    }
    return res.json();
};



export const getMeetings = async (token) => {
    const res = await fetch(`${BASE_URL}/auth/employee/meetings`, {
        headers: { Authorization: `Bearer ${token}` }
    });
    if (!res.ok) {
        const text = await res.text();
        throw new Error(text || "Failed to fetch meetings");
    }
    return res.json();
};



export const getUsers = async (token) => {
    const res = await fetch(`${BASE_URL}/auth/hr/users`, {
        headers: { Authorization: `Bearer ${token}` }
    });
    if (!res.ok) {
        const text = await res.text();
        throw new Error(text || "Failed to fetch users");
    }
    return res.json();
};



export const scheduleGoogleMeet = async (token, meetingData) => {
    const res = await fetch(`${BASE_URL}/api/v1/meetings/schedule`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`
        },
        body: JSON.stringify(meetingData)
    });
    if (!res.ok) {
        const text = await res.text();
        throw new Error(text || "Failed to schedule Google Meet");
    }
    return res.json();
};

export const getAllGoogleMeetings = async (token) => {
    const res = await fetch(`${BASE_URL}/api/v1/meetings/all`, {
        headers: { Authorization: `Bearer ${token}` }
    });
    if (!res.ok) {
        const text = await res.text();
        throw new Error(text || "Failed to fetch meetings");
    }
    return res.json();
};

export const getGoogleMeetsByEmployee = async (token, email) => {
    const res = await fetch(`${BASE_URL}/api/v1/meetings/employee/${encodeURIComponent(email)}`, {
        headers: { Authorization: `Bearer ${token}` }
    });
    if (!res.ok) {
        const text = await res.text();
        throw new Error(text || "Failed to fetch Google meets");
    }
    return res.json();
};

export const cancelGoogleMeet = async (token, meetingId) => {
    const res = await fetch(`${BASE_URL}/api/v1/meetings/${meetingId}`, {
        method: "DELETE",
        headers: { Authorization: `Bearer ${token}` }
    });
    if (!res.ok) {
        const text = await res.text();
        throw new Error(text || "Failed to cancel meeting");
    }
    return res.text();
};


export const updateMeetingAttendees = async (token, meetingId, emails) => {
    const res = await fetch(`${BASE_URL}/api/v1/meetings/${meetingId}/attendees`, {
        method: "PATCH",
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`
        },
        body: JSON.stringify(emails)
    });
    if (!res.ok) {
        const text = await res.text();
        throw new Error(text || "Failed to update attendees");
    }
    return res.json();
};
