import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";
import Navbar from "../components/Navbar";

export default function Search() {
  const [mode, setMode] = useState("prefix");
  const [q, setQ] = useState("");
  const [data, setData] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function run(nextMode, query) {
    setError("");
    setLoading(true);
    try {
      const res = await api.get("/search/questions", { params: { mode: nextMode, q: query } });
      setData(res.data);
    } catch (err) {
      setError(err.response?.data?.message || "Search failed");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    run("all", "");
  }, []);

  function handleSubmit(e) {
    e.preventDefault();
    run(mode, q);
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar />
      <main className="max-w-4xl mx-auto px-4 py-6 space-y-6">
        <Link to="/" className="text-sm text-indigo-600">&larr; Dashboard</Link>
        <h1 className="text-2xl font-bold">Search Questions</h1>

        <form onSubmit={handleSubmit} className="bg-white rounded-lg shadow p-4 flex flex-wrap gap-2">
          <select value={mode} onChange={(e) => setMode(e.target.value)} className="border rounded px-3 py-2">
            <option value="prefix">Starts with</option>
            <option value="keyword">Contains keyword</option>
          </select>
          <input
            value={q}
            onChange={(e) => setQ(e.target.value)}
            placeholder="Type to search..."
            className="flex-1 min-w-40 border rounded px-3 py-2"
          />
          <button className="bg-indigo-600 text-white rounded px-4 py-2 hover:bg-indigo-700">Search</button>
          <button
            type="button"
            onClick={() => {
              setQ("");
              run("all", "");
            }}
            className="bg-gray-200 rounded px-4 py-2 hover:bg-gray-300"
          >
            Browse A-Z
          </button>
        </form>

        {error && <p className="text-red-600">{error}</p>}
        {loading && <p className="text-gray-600">Searching...</p>}

        {data && (
          <>
            <p className="text-sm text-gray-600">
              Binary Search Tree: {data.treeSize} questions, height {data.treeHeight}. Showing{" "}
              {data.results.length} result(s) ({data.mode === "all" ? "alphabetical, in-order traversal" : data.mode}).
            </p>
            <div className="space-y-3">
              {data.results.map((r) => (
                <Link
                  key={r.id}
                  to={`/practice/${r.subcategoryId}`}
                  className="block bg-white rounded-lg shadow p-4 hover:ring-1 hover:ring-indigo-300"
                >
                  <p className="text-xs text-gray-500">
                    {r.subcategoryName} &middot; {r.difficulty} &middot; {r.type}
                  </p>
                  <p>{r.questionText}</p>
                </Link>
              ))}
              {data.results.length === 0 && <p className="text-gray-600">No questions found.</p>}
            </div>
          </>
        )}
      </main>
    </div>
  );
}