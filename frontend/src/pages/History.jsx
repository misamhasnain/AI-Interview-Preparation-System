import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";
import Navbar from "../components/Navbar";

export default function History() {
  const [attempts, setAttempts] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api
      .get("/practice/history")
      .then((res) => setAttempts(res.data))
      .catch(() => setError("Could not load history"))
      .finally(() => setLoading(false));
  }, []);

  const mcq = attempts.filter((a) => a.type === "MCQ");
  const correctCount = mcq.filter((a) => a.correct).length;

  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar />
      <main className="max-w-4xl mx-auto px-4 py-6 space-y-6">
        <Link to="/" className="text-sm text-indigo-600">&larr; Dashboard</Link>
        <h1 className="text-2xl font-bold">My History</h1>
        {error && <p className="text-red-600">{error}</p>}
        {!loading && !error && attempts.length === 0 && (
          <p className="text-gray-600">No attempts yet. Start practicing from the dashboard.</p>
        )}

        {mcq.length > 0 && (
          <div className="bg-indigo-50 border border-indigo-200 rounded-lg p-4">
            MCQ accuracy: <b>{correctCount}</b> / {mcq.length} correct
          </div>
        )}

        <div className="space-y-3">
          {attempts.map((a) => (
            <div key={a.id} className="bg-white rounded-lg shadow p-4 flex justify-between gap-4">
              <div>
                <p className="text-xs text-gray-500">
                  {a.type} &middot; {new Date(a.attemptedAt).toLocaleString()}
                </p>
                <p>{a.questionText}</p>
              </div>
              <div className="shrink-0 text-sm font-medium">
                {a.correct === true && <span className="text-green-700">Correct</span>}
                {a.correct === false && <span className="text-red-700">Incorrect</span>}
                {a.correct === null && <span className="text-gray-500">Not graded</span>}
              </div>
            </div>
          ))}
        </div>
      </main>
    </div>
  );
}