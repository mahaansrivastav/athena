import ReactMarkdown from "react-markdown";

/**
 * Displays one content item. Markdown is rendered with react-markdown; HTML is
 * injected as-is (safe here because it's the user's own content in a personal app).
 */
function ContentReader({ item, onEdit, onDelete }) {
  if (!item) {
    return (
      <div className="reader empty">
        <p>Select a note from the left, or create one.</p>
      </div>
    );
  }

  return (
    <div className="reader">
      <div className="reader-header">
        <div>
          <span className="kind-badge">{item.kind}</span>
          <h2>{item.title}</h2>
        </div>
        <div className="reader-actions">
          <button type="button" onClick={() => onEdit(item)}>Edit</button>
          <button type="button" className="danger" onClick={() => onDelete(item)}>Delete</button>
        </div>
      </div>

      <div className="reader-body">
        {item.contentType === "MARKDOWN" ? (
          <ReactMarkdown>{item.content}</ReactMarkdown>
        ) : (
          <div dangerouslySetInnerHTML={{ __html: item.content }} />
        )}
      </div>
    </div>
  );
}

export default ContentReader;
