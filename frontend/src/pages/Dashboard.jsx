
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

const cleanSnippet = (snippet = "") => {
  return snippet
    .replace(/&#39;/g, "'")
    .replace(/&amp;/g, "&")
    .replace(/&quot;/g, '"')
    .replace(/&lt;/g, "<")
    .replace(/&gt;/g, ">")
    .replace(/[\u200B-\u200D\uFEFF]/g, "")
    .replace(/\s+/g, " ")
    .trim();
};

const classifyEmail = (email) => {
  const text = `${email.subject || ""} ${email.snippet || ""}`.toLowerCase();

  const categories = {
    INTERVIEW: [
      "interview invitation",
      "interview scheduled",
      "interview confirmed",
      "schedule an interview",
      "interview round",
      "interview shortlisted",
    ],

    ASSESSMENT: [
      "online assessment",
      "coding assessment",
      "coding test",
      "technical assessment",
      "aptitude test",
      "hackathon",
    ],

    OFFER: [
      "offer letter",
      "job offer",
      "employment offer",
      "offer of employment",
      "joining letter",
    ],

    REJECTION: [
      "application rejected",
      "not selected",
      "regret to inform",
      "rejected your application",
    ],

    APPLICATION: [
      "application received",
      "application submitted",
      "thank you for applying",
      "job application",
      "application confirmation",
      "internship opportunity",
      "placement drive",
      "campus hiring",
      "recruitment drive",
      "job opportunity",
      "career opportunity",
      "shortlisted for",
      "hiring opportunity",
    ],
  };

  for (const [category, keywords] of Object.entries(categories)) {
    if (keywords.some((keyword) => text.includes(keyword))) {
      return category;
    }
  }

  return "OTHER";
};

function Dashboard() {
  const navigate = useNavigate();

  const [stats, setStats] = useState({
    totalApplications: 0,
    applied: 0,
    interviews: 0,
    offers: 0,
    rejected: 0,
  });

  const [loading, setLoading] = useState(true);
  const [upcomingInterviews, setUpcomingInterviews] = useState([]);
  const [recentApplications, setRecentApplications] = useState([]);
  const [error, setError] = useState("");
  const [gmailEmails, setGmailEmails] = useState([]);
const [gmailLoading, setGmailLoading] = useState(true);
const [gmailError, setGmailError] = useState("");
const [gmailSearch, setGmailSearch] = useState("");
const [gmailCategory, setGmailCategory] = useState("ALL");

  useEffect(() => {
    const fetchDashboard = async () => {
      try {
        const response = await api.get("/dashboard");
        setStats(response.data);
        const applicationsResponse = await api.get("/applications");

        const recent = [...applicationsResponse.data]
  .sort(
    (a, b) =>
      new Date(b.appliedDate) - new Date(a.appliedDate)
  )
  .slice(0, 5);

setRecentApplications(recent);

const interviews = applicationsResponse.data.filter((application) => {
  return (
    application.status === "INTERVIEW" &&
    application.interviewDate &&
    new Date(application.interviewDate) >= new Date()
  );
});

setUpcomingInterviews(interviews);
      } catch (err) {
        setError("Unable to load dashboard. Please login again.");

        if (err.response?.status === 401 || err.response?.status === 403) {
          localStorage.removeItem("token");
          navigate("/login");
        }
      } finally {
        setLoading(false);
      }
    };

    fetchDashboard();
  }, [navigate]);

  const fetchGmailEmails = async () => {
  try {
    const response = await api.get("/gmail/emails");
    setGmailEmails(response.data);
  } catch (err) {
    console.error("Gmail fetch error:", err);
    setGmailError("Unable to load Gmail emails.");
  } finally {
    setGmailLoading(false);
  }
};

fetchGmailEmails();

  const filteredGmailEmails = gmailEmails.filter((email) => {
  const search = gmailSearch.toLowerCase();

  const matchesSearch =
    email.subject?.toLowerCase().includes(search) ||
    email.sender?.toLowerCase().includes(search) ||
    email.snippet?.toLowerCase().includes(search);

  const text = `${email.subject} ${email.snippet}`.toLowerCase();

  const categoryKeywords = {
    APPLICATION: ["application received", "job application", "application status"],
    INTERVIEW: ["interview", "interview invitation"],
    ASSESSMENT: ["assessment", "coding test", "online test"],
    OFFER: ["job offer", "offer letter", "offer of employment"],
    REJECTION: ["rejected", "rejection", "unfortunately"],
  };

  const matchesCategory =
    gmailCategory === "ALL" ||
    categoryKeywords[gmailCategory].some((keyword) =>
      text.includes(keyword)
    );

  return matchesSearch && matchesCategory;
});

  const handleLogout = () => {
    localStorage.removeItem("token");
    navigate("/login");
  };

  if (loading) {
    return <h2>Loading Dashboard...</h2>;
  }

return (
  <div className="dashboard-layout">

    {/* Sidebar */}
    <aside className="sidebar">
      <h2 className="sidebar-logo">CareerSlate</h2>

      <nav className="sidebar-nav">
        <button
          className="sidebar-link active"
          onClick={() => navigate("/dashboard")}
        >
          <span>▦</span> Dashboard
        </button>

        <button
  className="sidebar-link"
  onClick={() => navigate("/profile")}
>
  <span>♙</span> My Profile
</button>

        <button
          className="sidebar-link"
          onClick={() => navigate("/applications")}
        >
          <span>▣</span> My Applications
        </button>

        <button
          className="sidebar-link"
          onClick={() => navigate("/applications")}
        >
          <span>＋</span> Add Application
        </button>
      </nav>

      <button className="sidebar-logout" onClick={handleLogout}>
        ↪ Logout
      </button>
    </aside>

    {/* Main Dashboard */}
    <main className="dashboard-container">

      <header className="dashboard-header">
         <div>
    <h1>Dashboard</h1>
    <p>Welcome back! Here's your application overview.</p>
  </div>

  <button
    className="add-application-btn"
    onClick={() => navigate("/applications")}
  >
    + Add Application
  </button>
      </header>

      <h2 className="welcome-heading">Welcome to CareerSlate!</h2>
      <p>Track all your job applications in one place.</p>

      {error && <p style={{ color: "red" }}>{error}</p>}

      <div className="stats-container">

  <div className="stat-card total-card">
    <span className="stat-label">Total Applications</span>
    <h2>{stats.totalApplications}</h2>
  </div>

  <div className="stat-card applied-card">
    <span className="stat-label">Applied</span>
    <h2>{stats.applied}</h2>
  </div>

  <div className="stat-card interview-card-stat">
    <span className="stat-label">Interviews</span>
    <h2>{stats.interviews}</h2>
  </div>

  <div className="stat-card offer-card">
    <span className="stat-label">Offers</span>
    <h2>{stats.offers}</h2>
  </div>

  <div className="stat-card rejected-card">
    <span className="stat-label">Rejected</span>
    <h2>{stats.rejected}</h2>
  </div>

</div>

{/* Application Status Analytics */}
<div className="analytics-section">
  <h2>Application Status Overview</h2>
  <p className="analytics-subtitle">
    Track the progress of your job applications.
  </p>

  {[
    { label: "Applied", value: stats.applied, color: "#3B82F6" },
    { label: "Interviews", value: stats.interviews, color: "#D97706" },
    { label: "Offers", value: stats.offers, color: "#16A34A" },
    { label: "Rejected", value: stats.rejected, color: "#DC2626" },
  ].map((item) => {
    const percentage =
      stats.totalApplications > 0
        ? (item.value / stats.totalApplications) * 100
        : 0;

    return (
      <div className="analytics-row" key={item.label}>
        <div className="analytics-info">
          <span>{item.label}</span>
          <strong>{item.value}</strong>
        </div>

        <div className="analytics-bar">
          <div
            className="analytics-progress"
            style={{
              width: `${percentage}%`,
              backgroundColor: item.color,
            }}
          ></div>
        </div>
      </div>
    );
  })}
</div>

{/* Upcoming Interviews */}
<div className="upcoming-interviews">
  <div className="section-heading">
    <div>
      <h2>Upcoming Interviews</h2>
      <p>Keep track of your upcoming opportunities.</p>
    </div>

    <span className="interview-count">
      {upcomingInterviews.length} Scheduled
    </span>
  </div>


  {upcomingInterviews.length === 0 ? (
    <p className="empty-interviews">
      No upcoming interviews scheduled yet.
    </p>
  ) : (
    <div className="interview-list">
      {upcomingInterviews.map((application) => (
        <div className="interview-card" key={application.id}>
          <div className="interview-company">
            <h3>{application.company}</h3>
            <p>{application.role}</p>
          </div>

          <div className="interview-date">
            <span>Interview Date</span>
            <strong>
              {new Date(application.interviewDate).toLocaleDateString()}
            </strong>
            <small>
              {new Date(application.interviewDate).toLocaleTimeString([], {
                hour: "2-digit",
                minute: "2-digit",
              })}
            </small>
          </div>
        </div>
      ))}
    </div>
  )}
</div>

{/* Recent Applications */}
<div className="recent-applications">
  <div className="section-heading">
    <div>
      <h2>Recent Applications</h2>
      <p>Your latest job application activities.</p>
    </div>

    <button
      className="view-all-btn"
      onClick={() => navigate("/applications")}
    >
      View All
    </button>
  </div>

  {recentApplications.length === 0 ? (
    <p className="empty-applications">
      No applications added yet.
    </p>
  ) : (
    <div className="recent-application-list">
      {recentApplications.map((application) => (
        <div className="recent-application-card" key={application.id}>
          <div className="recent-company">
            <h3>{application.company}</h3>
            <p>{application.role}</p>
          </div>

          <div className="recent-platform">
            <span>Platform</span>
            <strong>{application.platform}</strong>
          </div>

          <div className="recent-status">
            <span
              className={`status-badge ${application.status?.toLowerCase()}`}
            >
              {application.status}
            </span>
          </div>

          <div className="recent-date">
            <span>Applied Date</span>
            <strong>
              {application.appliedDate
                ? new Date(application.appliedDate).toLocaleDateString()
                : "N/A"}
            </strong>
          </div>
        </div>
      ))}
    </div>
  )}
</div>

{/* Recent Gmail Updates */}
<div className="gmail-updates-section">
  <div className="section-heading">
    <div>
      <h2>Recent Gmail Updates</h2>
      <p>Stay updated with your latest emails.</p>
    </div>

    <span className="interview-count">
      {gmailEmails.length} Emails
    </span>
  </div>

  <input
  type="text"
  className="gmail-search"
  placeholder="Search by sender or subject..."
  value={gmailSearch}
  onChange={(e) => setGmailSearch(e.target.value)}
/>

<div className="gmail-filter-buttons">
  {[
    { label: "All", value: "ALL" },
    { label: "Application", value: "APPLICATION" },
    { label: "Interview", value: "INTERVIEW" },
    { label: "Assessment", value: "ASSESSMENT" },
    { label: "Offer", value: "OFFER" },
    { label: "Rejection", value: "REJECTION" },
  ].map((category) => (
    <button
      key={category.value}
      className={`gmail-filter-btn ${
        gmailCategory === category.value ? "active" : ""
      }`}
      onClick={() => setGmailCategory(category.value)}
    >
      {category.label}
    </button>
  ))}
</div>

  {gmailLoading ? (
    <p>Loading Gmail emails...</p>
  ) : gmailError ? (
    <p>{gmailError}</p>
  ) : gmailEmails.length === 0 ? (
  <p>No recent emails found.</p>
) : filteredGmailEmails.length === 0 ? (
  <p>No emails match your search.</p>
) : (
    <div className="gmail-email-list">
      {filteredGmailEmails.slice(0, 20).map((email, index) => (
        <div className="gmail-email-card" key={email.id || index}>
          <div>
  <span className={`gmail-category-badge ${classifyEmail(email).toLowerCase()}`}>
    {classifyEmail(email)}
  </span>

  <h3>{email.subject || "No subject"}</h3>
  <p>{email.sender}</p>
  <small>{cleanSnippet(email.snippet)}</small>
</div>

          <span>
            {email.date
              ? new Date(email.date).toLocaleDateString()
              : ""}
          </span>
        </div>
      ))}
    </div>
  )}
</div>
    </main>
  </div>
);
}

export default Dashboard;
