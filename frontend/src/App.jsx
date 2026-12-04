import { useEffect, useState } from "react";
import api from "./services/api";

function App() {
  const [status, setStatus] = useState("loading");
  const [message, setMessage] = useState("");

  useEffect(() => {
    api
      .get("/health")
      .then((res) => {
        setMessage(res.data.message);
        setStatus("connected");
      })
      .catch(() => setStatus("error"));
  }, []);

  return (
    <div style={{ padding: "2rem", textAlign: "left" }}>
      <h1>AI Interview Preparation System</h1>
      {status === "loading" && <p>Checking backend...</p>}
      {status === "connected" && <p style={{ color: "green" }}>{message}</p>}
      {status === "error" && (
        <p style={{ color: "red" }}>Cannot reach the backend. Is it running on port 8080?</p>
      )}
    </div>
  );
}

export default App;