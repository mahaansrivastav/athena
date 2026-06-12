import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { getMe, clearToken } from "../api/auth";
import {
  listSubjects, createSubject, deleteSubject,
  listTopics, createTopic, deleteTopic,
  listContentItems, getContentItem, createContentItem, updateContentItem, deleteContentItem,
} from "../api/content";
import ContentReader from "../components/ContentReader";
import ContentForm from "../components/ContentForm";

function WorkspacePage() {
  const navigate = useNavigate();
  const [user, setUser] = useState(null);

  const [subjects, setSubjects] = useState([]);
  const [topicsBySubject, setTopicsBySubject] = useState({});
  const [itemsByTopic, setItemsByTopic] = useState({});
  const [openSubjects, setOpenSubjects] = useState({});
  const [openTopics, setOpenTopics] = useState({});

  const [selectedItem, setSelectedItem] = useState(null);
  const [mode, setMode] = useState("read"); // "read" | "create" | "edit"
  const [createTopicId, setCreateTopicId] = useState(null);

  useEffect(() => {
    getMe().then(setUser).catch(() => navigate("/login"));
    refreshSubjects();
  }, []);

  function refreshSubjects() {
    listSubjects().then(setSubjects);
  }

  async function toggleSubject(id) {
    if (!topicsBySubject[id]) {
      const topics = await listTopics(id);
      setTopicsBySubject((prev) => ({ ...prev, [id]: topics }));
    }
    setOpenSubjects((prev) => ({ ...prev, [id]: !prev[id] }));
  }

  async function toggleTopic(id) {
    if (!itemsByTopic[id]) {
      const items = await listContentItems(id);
      setItemsByTopic((prev) => ({ ...prev, [id]: items }));
    }
    setOpenTopics((prev) => ({ ...prev, [id]: !prev[id] }));
  }

  async function reloadTopics(subjectId) {
    const topics = await listTopics(subjectId);
    setTopicsBySubject((prev) => ({ ...prev, [subjectId]: topics }));
  }

  async function reloadItems(topicId) {
    const items = await listContentItems(topicId);
    setItemsByTopic((prev) => ({ ...prev, [topicId]: items }));
    return items;
  }

  async function openItem(itemId) {
    const item = await getContentItem(itemId);
    setSelectedItem(item);
    setMode("read");
  }

  async function addSubject() {
    const title = window.prompt("New subject title:");
    if (!title) return;
    await createSubject(title, "");
    refreshSubjects();
  }

  async function addTopic(subjectId) {
    const title = window.prompt("New topic title:");
    if (!title) return;
    await createTopic(subjectId, title);
    await reloadTopics(subjectId);
    setOpenSubjects((prev) => ({ ...prev, [subjectId]: true }));
  }

  function addNote(topicId) {
    setCreateTopicId(topicId);
    setSelectedItem(null);
    setMode("create");
  }

  async function saveNote(payload) {
    let saved;
    if (mode === "edit" && selectedItem) {
      saved = await updateContentItem(selectedItem.id, payload);
    } else {
      saved = await createContentItem(payload);
    }
    await reloadItems(payload.topicId);
    setOpenTopics((prev) => ({ ...prev, [payload.topicId]: true }));
    setSelectedItem(saved);
    setMode("read");
  }

  async function removeSubject(subjectId) {
    if (!window.confirm("Delete this subject and everything in it?")) return;
    await deleteSubject(subjectId);
    if (selectedItem) setSelectedItem(null);
    refreshSubjects();
  }

  async function removeTopic(subjectId, topicId) {
    if (!window.confirm("Delete this topic and its notes?")) return;
    await deleteTopic(topicId);
    await reloadTopics(subjectId);
  }

  async function removeItem(item) {
    if (!window.confirm("Delete this note?")) return;
    await deleteContentItem(item.id);
    await reloadItems(item.topicId);
    if (selectedItem?.id === item.id) setSelectedItem(null);
  }

  function logout() {
    clearToken();
    navigate("/login");
  }

  return (
    <div className="workspace">
      <header className="topbar">
        <strong>Athena</strong>
        <span className="spacer" />
        {user && <span className="muted">{user.email}</span>}
        <button type="button" className="secondary" onClick={logout}>Log out</button>
      </header>

      <div className="layout">
        <aside className="sidebar">
          <div className="sidebar-head">
            <span>Subjects</span>
            <button type="button" onClick={addSubject}>+ Subject</button>
          </div>

          {subjects.length === 0 && <p className="muted small">No subjects yet. Add one!</p>}

          <ul className="tree">
            {subjects.map((subject) => (
              <li key={subject.id}>
                <div className="tree-row">
                  <button type="button" className="tree-toggle" onClick={() => toggleSubject(subject.id)}>
                    {openSubjects[subject.id] ? "▾" : "▸"} {subject.title}
                  </button>
                  <span className="row-actions">
                    <button type="button" title="Add topic" onClick={() => addTopic(subject.id)}>+</button>
                    <button type="button" title="Delete subject" className="danger" onClick={() => removeSubject(subject.id)}>✕</button>
                  </span>
                </div>

                {openSubjects[subject.id] && (
                  <ul className="tree">
                    {(topicsBySubject[subject.id] || []).map((topic) => (
                      <li key={topic.id}>
                        <div className="tree-row">
                          <button type="button" className="tree-toggle" onClick={() => toggleTopic(topic.id)}>
                            {openTopics[topic.id] ? "▾" : "▸"} {topic.title}
                          </button>
                          <span className="row-actions">
                            <button type="button" title="Add note" onClick={() => addNote(topic.id)}>+</button>
                            <button type="button" title="Delete topic" className="danger" onClick={() => removeTopic(subject.id, topic.id)}>✕</button>
                          </span>
                        </div>

                        {openTopics[topic.id] && (
                          <ul className="tree leaf">
                            {(itemsByTopic[topic.id] || []).map((item) => (
                              <li key={item.id}>
                                <button
                                  type="button"
                                  className={"tree-leaf" + (selectedItem?.id === item.id ? " active" : "")}
                                  onClick={() => openItem(item.id)}
                                >
                                  {item.title}
                                </button>
                              </li>
                            ))}
                            {(itemsByTopic[topic.id] || []).length === 0 && (
                              <li className="muted small">no notes</li>
                            )}
                          </ul>
                        )}
                      </li>
                    ))}
                  </ul>
                )}
              </li>
            ))}
          </ul>
        </aside>

        <main className="content">
          {mode === "read" && (
            <ContentReader
              item={selectedItem}
              onEdit={(item) => setMode("edit")}
              onDelete={removeItem}
            />
          )}
          {(mode === "create" || mode === "edit") && (
            <ContentForm
              initial={mode === "edit" ? selectedItem : null}
              topicId={createTopicId}
              onSave={saveNote}
              onCancel={() => setMode("read")}
            />
          )}
        </main>
      </div>
    </div>
  );
}

export default WorkspacePage;
