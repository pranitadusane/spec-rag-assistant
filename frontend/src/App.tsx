import { useState } from 'react';

interface Citation {
  document: string;
  page: number;
  excerpt: string;
}

export default function App() {
  const [question, setQuestion] = useState(
    'What is the maximum battery enclosure intrusion limit?'
  );
  const [answer, setAnswer] = useState('');
  const [citations, setCitations] = useState<Citation[]>([]);
  const [loading, setLoading] = useState(false);

  const askQuestion = async () => {
    setLoading(true);
    try {
      const res = await fetch('http://localhost:8080/api/query', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ question, topK: 3 }),
      });
      const data = await res.json();
      setAnswer(data.answer);
      setCitations(data.citations || []);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ fontFamily: 'sans-serif', maxWidth: '880px', margin: '40px auto', padding: '0 20px' }}>
      <h1>Engineering Spec RAG Assistant</h1>
      <p>Citation-Grounded Compliance Q&amp;A (Java 21 + Spring Boot + AWS S3 + React)</p>

      <div style={{ display: 'flex', gap: '10px', marginBottom: '20px' }}>
        <input
          type="text"
          value={question}
          onChange={(e) => setQuestion(e.target.value)}
          style={{ flex: 1, padding: '10px', fontSize: '15px' }}
          placeholder="Ask about FMVSS 301, battery intrusion, or test protocols..."
        />
        <button onClick={askQuestion} disabled={loading} style={{ padding: '10px 18px' }}>
          {loading ? 'Searching...' : 'Ask Standard'}
        </button>
      </div>

      {answer && (
        <div style={{ background: '#f6f8fa', padding: '16px', borderRadius: '6px', marginBottom: '20px' }}>
          <h3>Grounded Answer</h3>
          <p>{answer}</p>
        </div>
      )}

      {citations.length > 0 && (
        <div>
          <h3>Source Citations</h3>
          {citations.map((c, idx) => (
            <div key={idx} style={{ borderLeft: '3px solid #0969da', paddingLeft: '12px', marginBottom: '12px' }}>
              <strong>{c.document}</strong> — Page {c.page}
              <p style={{ margin: '4px 0', color: '#444' }}>{c.excerpt}</p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
