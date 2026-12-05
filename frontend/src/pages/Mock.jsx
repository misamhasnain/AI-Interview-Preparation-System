import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";
import Navbar from "../components/Navbar";

export default function Mock() {
  const [topics, setTopics] = useState([]);
  const [subcategoryId, setSubcategoryId] = useState("");
  const [limit, setLimit] = useState(5);
  const [session, setSession] = useState(null);
  const [answers, setAnswers] = useState({}); // questionId -> { selectedOptionId, answerText }
  const [graded, setGraded] = useState({}); // questionId -> result from the server
  const [done, setDone] = useState(false);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    async function loadTopics() {
      try {
        const cats = (await api.get("/categories")).data;
        const lists = await Promise.all(
          cats.map((c) => api.get(`/categories/${c.id}/subcategories`).then((r) => r.data))
        );
        const flat = [];
        cats.forEach((c, i) => lists[i].forEach((s) => flat.push({ id: s.id, label: `${c.name} / ${s.name}` })));
        setTopics(flat);
      } catch {
        setError("Could not load topics");
      }
    }
    loadTopics();
  }, []);

  async function start() {
    setError("");
    setBusy(true);
    try {
      const params = { limit };
      if (subcategoryId) params.subcategoryId = subcategoryId;
      const { data } = await api.post("/mock/start", null, { params });
      setSession(data);
      setAnswers({});
      setGraded({});
      setDone(false);
    } catch (err) {
      setError(err.response?.data?.message || "Could not start the interview");
    } finally {
      setBusy(false);
    }
  }

  async function submitCurrent() {
    const q = session.question;
    if (graded[q.id]) return;
    const a = answers[q.id];
    let payload = null;
    if (q.type === "MCQ" && a?.selectedOptionId) {
      payload = { questionId: q.id, selectedOptionId: a.selectedOptionId };
    } else if (q.type !== "MCQ" && a?.answerText?.trim()) {
      payload = { questionId: q.id, answerText: a.answerText };
    }
    if (!payload) return;
    const { data } = await api.post("/practice/submit", { answers: [payload] });
    setGraded((g) => ({ ...g, [q.id]: data.results[0] }));
  }

  async function move(action) {
    setError("");
    setBusy(true);
    try {
      await submitCurrent();
      const { data } = await api.post(`/mock/${session.sessionId}/${action}`);
      setSession(data);
    } catch (err) {
      setError(err.response?.data?.message || "Action failed");
    } finally {
      setBusy(false);
    }
  }

  async function finish() {
    setError("");
    setBusy(true);
    try {
      await submitCurrent();
      setDone(true);
    } catch (err) {
      setError(err.response?.data?.message || "Could not finish");
    } finally {
      setBusy(false);
    }
  }

  const q = session?.question;
  const locked = q ? !!graded[q.id] : false;
  const results = Object.values(graded);
  const mcqResults = results.filter((r) => r.correct !== null);

  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar />
      <main className="max-w-4xl mx-auto px-4 py-6 space-y-6">
        <Link to="/" className="text-sm text-indigo-600">&larr; Dashboard</Link>
        <h1 className="text-2xl font-bold">Mock Interview</h1>
        {error && <p className="text-red-600">{error}</p>}

        {(!session || done) && (
          <div className="bg-white rounded-lg shadow p-4 space-y-3">
            {done && (
              <div className="bg-indigo-50 border border-indigo-200 rounded p-3">
                Interview finished. MCQ score: <b>{mcqResults.filter((r) => r.correct).length}</b> / {mcqResults.length}.
                Descriptive answers are saved in your history.
              </div>
            )}
            <p className="text-sm text-gray-600">
              Questions are asked in queue order (first in, first out). You can go back to earlier questions.
            </p>
            <div className="flex flex-wrap gap-2">
              <select value={subcategoryId} onChange={(e) => setSubcategoryId(e.target.value)} className="border rounded px-3 py-2">
                <option value="">All topics</option>
                {topics.map((t) => (
                  <option key={t.id} value={t.id}>{t.label}</option>
                ))}
              </select>
              <input
                type="number"
                min={1}
                max={20}
                value={limit}
                onChange={(e) => setLimit(Number(e.target.value))}
                className="w-24 border rounded px-3 py-2"
                title="Number of questions"
              />
              <button
                onClick={start}
                disabled={busy}
                className="bg-indigo-600 text-white rounded px-4 py-2 hover:bg-indigo-700 disabled:opacity-60"
              >
                {done ? "Start another" : "Start interview"}
              </button>
            </div>
          </div>
        )}

        {session && !done && q && (
          <div className="bg-white rounded-lg shadow p-4 space-y-4">
            <p className="text-xs text-gray-500">
              Question {session.position} of {session.total} &middot; {q.subcategoryName} &middot; {q.difficulty} &middot; {q.type}
            </p>
            <p className="font-medium">{q.questionText}</p>

            {q.type === "MCQ" ? (
              <div className="space-y-2">
                {q.options.map((o) => {
                  const r = graded[q.id];
                  let style = "border";
                  if (r) {
                    if (o.id === r.correctOptionId) style = "border-green-500 bg-green-50";
                    else if (o.id === answers[q.id]?.selectedOptionId) style = "border-red-500 bg-red-50";
                  }
                  return (
                    <label key={o.id} className={`flex items-center gap-2 rounded px-3 py-2 cursor-pointer ${style}`}>
                      <input
                        type="radio"
                        name={`mock-${q.id}`}
                        disabled={locked}
                        checked={answers[q.id]?.selectedOptionId === o.id}
                        onChange={() => setAnswers({ ...answers, [q.id]: { selectedOptionId: o.id } })}
                      />
                      {o.text}
                    </label>
                  );
                })}
              </div>
            ) : (
              <textarea
                rows={4}
                disabled={locked}
                placeholder="Write your answer..."
                value={answers[q.id]?.answerText || ""}
                onChange={(e) => setAnswers({ ...answers, [q.id]: { answerText: e.target.value } })}
                className="w-full border rounded px-3 py-2"
              />
            )}

            {graded[q.id] && (
              <div className="text-sm bg-gray-50 rounded p-3 space-y-1">
                {graded[q.id].correct !== null && (
                  <p className={graded[q.id].correct ? "text-green-700" : "text-red-700"}>
                    {graded[q.id].correct ? "Correct" : "Incorrect"}
                  </p>
                )}
                {graded[q.id].explanation && <p>Explanation: {graded[q.id].explanation}</p>}
                {graded[q.id].modelAnswer && <p>Model answer: {graded[q.id].modelAnswer}</p>}
              </div>
            )}

            <div className="flex items-center justify-between">
              <button
                onClick={() => move("previous")}
                disabled={busy || !session.canGoBack}
                className="bg-gray-200 rounded px-4 py-2 hover:bg-gray-300 disabled:opacity-50"
              >
                Back
              </button>
              <span className="text-sm text-gray-500">{session.remaining} left in queue</span>
              {session.hasNext ? (
                <button
                  onClick={() => move("next")}
                  disabled={busy}
                  className="bg-indigo-600 text-white rounded px-4 py-2 hover:bg-indigo-700 disabled:opacity-60"
                >
                  Next
                </button>
              ) : (
                <button
                  onClick={finish}
                  disabled={busy}
                  className="bg-green-600 text-white rounded px-4 py-2 hover:bg-green-700 disabled:opacity-60"
                >
                  Finish
                </button>
              )}
            </div>
          </div>
        )}
      </main>
    </div>
  );
}