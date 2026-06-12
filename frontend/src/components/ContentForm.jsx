import { useState } from "react";

/**
 * Form to create or edit a content item. `initial` is null when creating.
 * Calls onSave with the full payload the API expects.
 */
function ContentForm({ initial, topicId, onSave, onCancel }) {
  const [title, setTitle] = useState(initial?.title || "");
  const [kind, setKind] = useState(initial?.kind || "Notes");
  const [contentType, setContentType] = useState(initial?.contentType || "MARKDOWN");
  const [content, setContent] = useState(initial?.content || "");
  const [error, setError] = useState("");

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    try {
      await onSave({
        topicId: initial?.topicId || topicId,
        title,
        kind,
        contentType,
        content,
        orderIndex: initial?.orderIndex || 0,
      });
    } catch (err) {
      setError(err.response?.data?.error || "Could not save");
    }
  }

  return (
    <form onSubmit={handleSubmit} className="content-form">
      <h2>{initial ? "Edit note" : "New note"}</h2>
      {error && <p className="error">{error}</p>}

      <label>
        Title
        <input value={title} onChange={(e) => setTitle(e.target.value)} required />
      </label>

      <div className="row">
        <label>
          Kind (label)
          <input
            value={kind}
            onChange={(e) => setKind(e.target.value)}
            placeholder="Chapter, Notes, Lesson…"
            required
          />
        </label>
        <label>
          Format
          <select value={contentType} onChange={(e) => setContentType(e.target.value)}>
            <option value="MARKDOWN">Markdown</option>
            <option value="HTML">HTML</option>
          </select>
        </label>
      </div>

      <label>
        Content (paste your {contentType === "MARKDOWN" ? "markdown" : "HTML"})
        <textarea
          value={content}
          onChange={(e) => setContent(e.target.value)}
          rows={16}
          required
        />
      </label>

      <div className="form-buttons">
        <button type="submit">Save</button>
        <button type="button" className="secondary" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}

export default ContentForm;
