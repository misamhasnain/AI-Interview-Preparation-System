import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import api from "../services/api";
import Navbar from "../components/Navbar";

export default function Practice() {
  const { subcategoryId } = useParams();
  const [questions, setQuestions] = useState([]);
  const [selected, setSelected] = useState({}); // questionId -> optionId
  const [texts, setTexts] = useState({}); // questionId -> text
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);
    const [feedback, setFeedback] = useState({}); // questionId -> text
  const [feedbackLoading, setFeedbackLoading] = useState({}); // questionId -> bool

  useEffect(() => {
    api
      .get("/practice/questions", { params: { subcategoryId } })
      .then((res) => setQuestions(res.data))
      .catch(() => setError("Questions load nahi huay"));
  }, [subcategoryId]);

  async function handleSubmit() {
    setError("");
    const answers = questions
      .map((q) =>
        q.type === "MCQ"
          ? { questionId: q.id, selectedOptionId: selected[q.id] }
          : { questionId: q.id, answerText: texts[q.id] }
      )
      .filter((a) => a.selectedOptionId || (a.answerText && a.answerText.trim()));

    if (answers.length === 0) {
      setError("Kam az kam ek sawal ka jawab do");
      return;
    }
    setSubmitting(true);
    try {
      const { data } = await api.post("/practice/submit", { answers });
      setResult(data);
    } catch (err) {
      setError(err.response?.data?.message || "Submit fail hua");
    } finally {
      setSubmitting(false);
    }
  }

  function resultFor(questionId) {
    return result?.results.find((r) => r.questionId === questionId);
  }

    async function getFeedback(q) {
    setFeedbackLoading((s) => ({ ...s, [q.id]: true }));
    try {
      const { data } = await api.post("/ai/feedback", {
        questionId: q.id,
        answerText: texts[q.id],
      });
      setFeedback((s) => ({ ...s, [q.id]: data.feedback }));
    } catch (err) {
      setFeedback((s) => ({
        ...s,
        [q.id]: err.response?.data?.message || "AI feedback nahi mila",
      }));
    } finally {
      setFeedbackLoading((s) => ({ ...s, [q.id]: false }));
    }
  }


  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar />
      <main className="max-w-4xl mx-auto px-4 py-6 space-y-6">
        <Link to="/" className="text-sm text-indigo-600">&larr; Dashboard</Link>
        <h1 className="text-2xl font-bold">Practice</h1>
        {error && <p className="text-red-600">{error}</p>}

        {result && (
          <div className="bg-indigo-50 border border-indigo-200 rounded-lg p-4">
            MCQ score: <b>{result.mcqCorrect}</b> / {result.mcqTotal}
          </div>
        )}

        {questions.map((q) => {
          const r = resultFor(q.id);
          return (
            <div key={q.id} className="bg-white rounded-lg shadow p-4 space-y-3">
              <p className="text-xs text-gray-500">
                {q.subcategoryName} &middot; {q.difficulty} &middot; {q.type}
              </p>
              <p className="font-medium">{q.questionText}</p>

              {q.type === "MCQ" ? (
                <div className="space-y-2">
                  {q.options.map((o) => {
                    let style = "border";
                    if (r) {
                      if (o.id === r.correctOptionId) style = "border-green-500 bg-green-50";
                      else if (o.id === selected[q.id]) style = "border-red-500 bg-red-50";
                    }
                    return (
                      <label key={o.id} className={`flex items-center gap-2 rounded px-3 py-2 cursor-pointer ${style}`}>
                        <input
                          type="radio"
                          name={`q-${q.id}`}
                          disabled={!!result}
                          checked={selected[q.id] === o.id}
                          onChange={() => setSelected({ ...selected, [q.id]: o.id })}
                        />
                        {o.text}
                      </label>
                    );
                  })}
                </div>
              ) : (
                <textarea
                  rows={4}
                  disabled={!!result}
                  placeholder="Apna jawab likho..."
                  value={texts[q.id] || ""}
                  onChange={(e) => setTexts({ ...texts, [q.id]: e.target.value })}
                  className="w-full border rounded px-3 py-2"
                />
              )}

              {r && (
                <div className="text-sm bg-gray-50 rounded p-3 space-y-1">
                  {r.correct !== null && (
                    <p className={r.correct ? "text-green-700" : "text-red-700"}>
                      {r.correct ? "Sahi jawab" : "Galat jawab"}
                    </p>
                  )}
                  {r.explanation && <p>Explanation: {r.explanation}</p>}
                  {r.modelAnswer && <p>Model answer: {r.modelAnswer}</p>}
                </div>
              )}

                            {r && q.type !== "MCQ" && texts[q.id]?.trim() && (
                <div className="space-y-2">
                  <button
                    onClick={() => getFeedback(q)}
                    disabled={feedbackLoading[q.id]}
                    className="text-sm bg-indigo-100 text-indigo-700 rounded px-3 py-1 hover:bg-indigo-200 disabled:opacity-60"
                  >
                    {feedbackLoading[q.id] ? "AI soch raha hai..." : "Get AI feedback"}
                  </button>
                  {feedback[q.id] && (
                    <p className="text-sm bg-indigo-50 border border-indigo-100 rounded p-3 whitespace-pre-wrap">
                      {feedback[q.id]}
                    </p>
                  )}
                </div>
              )}
            </div>
          );
        })}

        {questions.length > 0 && !result && (
          <button
            onClick={handleSubmit}
            disabled={submitting}
            className="bg-indigo-600 text-white rounded px-4 py-2 hover:bg-indigo-700 disabled:opacity-60"
          >
            {submitting ? "Submit ho raha hai..." : "Submit"}
          </button>
        )}
        {result && (
          <button
            onClick={() => window.location.reload()}
            className="bg-gray-200 rounded px-4 py-2 hover:bg-gray-300"
          >
            Dobara try karo
          </button>
        )}
      </main>
    </div>
  );
}