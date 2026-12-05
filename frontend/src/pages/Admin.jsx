import { useEffect, useState } from "react";
import api from "../services/api";
import Navbar from "../components/Navbar";

const emptyForm = {
  type: "MCQ",
  difficultyId: 1,
  questionText: "",
  modelAnswer: "",
  explanation: "",
  options: [
    { text: "", correct: true },
    { text: "", correct: false },
  ],
};

export default function Admin() {
  const [categories, setCategories] = useState([]);
  const [subcategories, setSubcategories] = useState([]);
  const [difficulties, setDifficulties] = useState([]);
  const [categoryId, setCategoryId] = useState("");
  const [subcategoryId, setSubcategoryId] = useState("");
  const [questions, setQuestions] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [newSub, setNewSub] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    api.get("/categories").then((r) => setCategories(r.data));
    api.get("/difficulties").then((r) => setDifficulties(r.data));
  }, []);

  function loadSubcategories(id) {
    return api.get(`/categories/${id}/subcategories`).then((r) => setSubcategories(r.data));
  }

  function loadQuestions(id) {
    return api.get("/questions", { params: { subcategoryId: id } }).then((r) => setQuestions(r.data));
  }

  function onCategoryChange(id) {
    setCategoryId(id);
    setSubcategoryId("");
    setQuestions([]);
    setSubcategories([]);
    if (id) loadSubcategories(id);
  }

  function onSubcategoryChange(id) {
    setSubcategoryId(id);
    setQuestions([]);
    if (id) loadQuestions(id);
  }

  async function addSubcategory() {
    if (!newSub.trim() || !categoryId) return;
    setError("");
    try {
      await api.post(`/categories/${categoryId}/subcategories`, { name: newSub.trim() });
      setNewSub("");
      await loadSubcategories(categoryId);
    } catch (err) {
      setError(err.response?.data?.message || "Could not create subcategory");
    }
  }

  function setOption(i, patch) {
    setForm((f) => ({
      ...f,
      options: f.options.map((o, idx) => (idx === i ? { ...o, ...patch } : o)),
    }));
  }

  function setCorrect(i) {
    setForm((f) => ({
      ...f,
      options: f.options.map((o, idx) => ({ ...o, correct: idx === i })),
    }));
  }

  function startEdit(q) {
    setEditingId(q.id);
    setForm({
      type: q.type,
      difficultyId: difficulties.find((d) => d.name === q.difficulty)?.id || 1,
      questionText: q.questionText,
      modelAnswer: q.modelAnswer || "",
      explanation: q.explanation || "",
      options:
        q.options.length > 0
          ? q.options.map((o) => ({ text: o.text, correct: o.correct }))
          : emptyForm.options,
    });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function resetForm() {
    setEditingId(null);
    setForm(emptyForm);
  }

  async function handleSave(e) {
    e.preventDefault();
    setError("");
    setMessage("");
    if (!subcategoryId) {
      setError("Please select a subcategory first");
      return;
    }
    const body = {
      subcategoryId: Number(subcategoryId),
      difficultyId: Number(form.difficultyId),
      type: form.type,
      questionText: form.questionText,
      modelAnswer: form.modelAnswer || null,
      explanation: form.explanation || null,
      options: form.type === "MCQ" ? form.options : null,
    };
    try {
      if (editingId) {
        await api.put(`/questions/${editingId}`, body);
        setMessage("Question updated");
      } else {
        await api.post("/questions", body);
        setMessage("Question created");
      }
      resetForm();
      await loadQuestions(subcategoryId);
    } catch (err) {
      setError(err.response?.data?.message || "Could not save");
    }
  }

  async function handleDelete(id) {
    if (!window.confirm("Delete this question?")) return;
    setError("");
    try {
      await api.delete(`/questions/${id}`);
      await loadQuestions(subcategoryId);
    } catch (err) {
      setError(err.response?.data?.message || "Could not delete (this question may have attempts)");
    }
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar />
      <main className="max-w-4xl mx-auto px-4 py-6 space-y-6">
        <h1 className="text-2xl font-bold">Admin Panel</h1>
        {message && <p className="text-green-700">{message}</p>}
        {error && <p className="text-red-600">{error}</p>}

        <div className="bg-white rounded-lg shadow p-4 space-y-3">
          <div className="grid sm:grid-cols-2 gap-3">
            <select value={categoryId} onChange={(e) => onCategoryChange(e.target.value)} className="border rounded px-3 py-2">
              <option value="">Select category</option>
              {categories.map((c) => (
                <option key={c.id} value={c.id}>{c.name}</option>
              ))}
            </select>
            <select value={subcategoryId} onChange={(e) => onSubcategoryChange(e.target.value)} disabled={!categoryId} className="border rounded px-3 py-2">
              <option value="">Select subcategory</option>
              {subcategories.map((s) => (
                <option key={s.id} value={s.id}>{s.name}</option>
              ))}
            </select>
          </div>
          {categoryId && (
            <div className="flex gap-2">
              <input
                value={newSub}
                onChange={(e) => setNewSub(e.target.value)}
                placeholder="New subcategory name"
                className="flex-1 border rounded px-3 py-2"
              />
              <button type="button" onClick={addSubcategory} className="bg-gray-200 rounded px-3 py-2 hover:bg-gray-300">
                Add
              </button>
            </div>
          )}
        </div>

        {subcategoryId && (
          <form onSubmit={handleSave} className="bg-white rounded-lg shadow p-4 space-y-3">
            <h2 className="font-semibold">{editingId ? "Edit question" : "New question"}</h2>
            <div className="grid sm:grid-cols-2 gap-3">
              <select value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })} className="border rounded px-3 py-2">
                <option value="MCQ">MCQ</option>
                <option value="DESCRIPTIVE">DESCRIPTIVE</option>
              </select>
              <select value={form.difficultyId} onChange={(e) => setForm({ ...form, difficultyId: e.target.value })} className="border rounded px-3 py-2">
                {difficulties.map((d) => (
                  <option key={d.id} value={d.id}>{d.name}</option>
                ))}
              </select>
            </div>
            <textarea
              required
              rows={3}
              placeholder="Write the question"
              value={form.questionText}
              onChange={(e) => setForm({ ...form, questionText: e.target.value })}
              className="w-full border rounded px-3 py-2"
            />

            {form.type === "MCQ" ? (
              <div className="space-y-2">
                {form.options.map((o, i) => (
                  <div key={i} className="flex items-center gap-2">
                    <input type="radio" name="correct" checked={o.correct} onChange={() => setCorrect(i)} title="Correct answer" />
                    <input
                      required
                      value={o.text}
                      onChange={(e) => setOption(i, { text: e.target.value })}
                      placeholder={`Option ${i + 1}`}
                      className="flex-1 border rounded px-3 py-2"
                    />
                    {form.options.length > 2 && (
                      <button
                        type="button"
                        onClick={() =>
                          setForm((f) => {
                            const options = f.options.filter((_, idx) => idx !== i);
                            if (!options.some((x) => x.correct)) options[0].correct = true;
                            return { ...f, options };
                          })
                        }
                        className="text-red-600 text-sm"
                      >
                        Remove
                      </button>
                    )}
                  </div>
                ))}
                {form.options.length < 6 && (
                  <button
                    type="button"
                    onClick={() => setForm((f) => ({ ...f, options: [...f.options, { text: "", correct: false }] }))}
                    className="text-sm text-indigo-600"
                  >
                    + Add option
                  </button>
                )}
              </div>
            ) : (
              <textarea
                rows={3}
                placeholder="Model answer"
                value={form.modelAnswer}
                onChange={(e) => setForm({ ...form, modelAnswer: e.target.value })}
                className="w-full border rounded px-3 py-2"
              />
            )}

            <textarea
              rows={2}
              placeholder="Explanation (optional)"
              value={form.explanation}
              onChange={(e) => setForm({ ...form, explanation: e.target.value })}
              className="w-full border rounded px-3 py-2"
            />
            <div className="flex gap-2">
              <button className="bg-indigo-600 text-white rounded px-4 py-2 hover:bg-indigo-700">
                {editingId ? "Update" : "Save"}
              </button>
              {editingId && (
                <button type="button" onClick={resetForm} className="bg-gray-200 rounded px-4 py-2">
                  Cancel
                </button>
              )}
            </div>
          </form>
        )}

        {subcategoryId && (
          <div className="space-y-3">
            <h2 className="font-semibold">Questions in this subcategory ({questions.length})</h2>
            {questions.map((q) => (
              <div key={q.id} className="bg-white rounded-lg shadow p-4 flex justify-between gap-4">
                <div>
                  <p className="text-xs text-gray-500">{q.type} &middot; {q.difficulty} &middot; {q.source}</p>
                  <p>{q.questionText}</p>
                </div>
                <div className="flex gap-3 text-sm shrink-0">
                  <button onClick={() => startEdit(q)} className="text-indigo-600">Edit</button>
                  <button onClick={() => handleDelete(q.id)} className="text-red-600">Delete</button>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}