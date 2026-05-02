import { useEffect, useState } from 'react';
import client from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function QaPanel() {
  const { canPerformQa } = useAuth();
  const [reviews, setReviews] = useState([]);
  const [patients, setPatients] = useState([]);
  const [submissions, setSubmissions] = useState([]);
  const [form, setForm] = useState({ targetType: 'PATIENT', targetId: '', status: 'PENDING', comments: [{ fieldPath: '', message: '' }] });

  async function load() {
    const [reviewsResponse, patientsResponse, submissionsResponse] = await Promise.all([
      client.get('/qa'),
      client.get('/patients'),
      client.get('/forms/submissions')
    ]);
    setReviews(reviewsResponse.data);
    setPatients(patientsResponse.data);
    setSubmissions(submissionsResponse.data);
  }

  useEffect(() => {
    load();
  }, []);

  async function save(event) {
    event.preventDefault();
    await client.post('/qa', form);
    setForm({ ...form, targetId: '', comments: [{ fieldPath: '', message: '' }] });
    load();
  }

  async function updateStatus(id, nextStatus) {
    const current = reviews.find((review) => review.id === id);
    await client.put(`/qa/${id}`, { ...current, status: nextStatus });
    load();
  }

  const targets = form.targetType === 'PATIENT' ? patients : submissions;

  return <div className="grid gap-6 xl:grid-cols-[420px_1fr]">
    <section className="card">
      <h2 className="mb-4 text-2xl font-bold">Create QA Review</h2>
      {canPerformQa ? <form onSubmit={save} className="space-y-3">
        <select className="input" value={form.targetType} onChange={(event) => setForm({ ...form, targetType: event.target.value, targetId: '' })}>
          <option>PATIENT</option>
          <option>FORM_SUBMISSION</option>
        </select>
        <select required className="input" value={form.targetId} onChange={(event) => setForm({ ...form, targetId: event.target.value })}>
          <option value="">Select record</option>
          {targets.map((target) => <option key={target.id} value={target.id}>{form.targetType === 'PATIENT' ? `${target.patient?.name} - ${target.diagnosis}` : `${target.formName} - ${target.submittedByName}`}</option>)}
        </select>
        <select className="input" value={form.status} onChange={(event) => setForm({ ...form, status: event.target.value })}>
          <option>PENDING</option>
          <option>APPROVED</option>
          <option>REJECTED</option>
          <option>REQUIRES_REVISION</option>
        </select>
        <input className="input" placeholder="Field path" value={form.comments[0].fieldPath} onChange={(event) => setForm({ ...form, comments: [{ ...form.comments[0], fieldPath: event.target.value }] })} />
        <textarea className="input" placeholder="Feedback comment" value={form.comments[0].message} onChange={(event) => setForm({ ...form, comments: [{ ...form.comments[0], message: event.target.value }] })} />
        <button className="btn w-full">Save QA Review</button>
      </form> : <p className="text-sm text-slate-500">Medical personnel can view QA outcomes but cannot create or update reviews.</p>}
    </section>
    <section className="card">
      <h2 className="mb-4 text-2xl font-bold">QA Reviews</h2>
      <div className="space-y-3">
        {reviews.map((review) => <article key={review.id} className="rounded-xl border p-4">
          <div className="flex items-center justify-between">
            <div>
              <p className="font-semibold">{review.targetType}: {review.targetId}</p>
              <p className="text-sm text-slate-500">Reviewer {review.reviewerName}</p>
            </div>
            <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-semibold">{review.status}</span>
          </div>
          <p className="mt-2 text-sm">{review.comments?.[0]?.message}</p>
          {canPerformQa && <div className="mt-3 space-x-2">
            <button className="text-green-700" onClick={() => updateStatus(review.id, 'APPROVED')}>Approve</button>
            <button className="text-red-700" onClick={() => updateStatus(review.id, 'REJECTED')}>Reject</button>
            <button className="text-amber-700" onClick={() => updateStatus(review.id, 'REQUIRES_REVISION')}>Revision</button>
          </div>}
        </article>)}
      </div>
    </section>
  </div>;
}
