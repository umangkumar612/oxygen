import { useEffect, useState } from 'react';
import client from '../api/client';
import DynamicFormRenderer from '../components/forms/DynamicFormRenderer';
import { useAuth } from '../context/AuthContext';

const defaultSchema = JSON.stringify([
  { name: 'incidentType', label: 'Incident Type', type: 'select', required: true, options: ['Clinical', 'Safety', 'Collision'] },
  { name: 'description', label: 'Description', type: 'textarea', required: true },
  { name: 'severity', label: 'Severity', type: 'select', options: ['Low', 'Medium', 'High'] }
], null, 2);

export default function Forms() {
  const { user } = useAuth();
  const [forms, setForms] = useState([]);
  const [selected, setSelected] = useState(null);
  const [submissions, setSubmissions] = useState([]);
  const [builder, setBuilder] = useState({ name: 'Incident Reporting', category: 'Incident', description: '', schema: defaultSchema });
  const [message, setMessage] = useState('');
  const canManage = user?.role !== 'MEDICAL_PERSONNEL';

  async function load() {
    const [formsResponse, submissionsResponse] = await Promise.all([client.get('/forms'), client.get('/forms/submissions')]);
    setForms(formsResponse.data);
    setSelected((current) => formsResponse.data.find((item) => item.id === current?.id) || formsResponse.data[0] || null);
    setSubmissions(submissionsResponse.data);
  }

  useEffect(() => {
    load();
  }, []);

  async function createForm(event) {
    event.preventDefault();
    await client.post('/forms', {
      name: builder.name,
      category: builder.category,
      description: builder.description,
      fields: JSON.parse(builder.schema)
    });
    setMessage('Form definition saved');
    load();
  }

  async function submit(payload) {
    await client.post(`/forms/${selected.id}/submissions`, payload);
    setMessage('Dynamic form submission stored');
    load();
  }

  return <div className="grid gap-6 xl:grid-cols-[420px_1fr]">
    <section className="space-y-4">
      {canManage && <div className="card">
        <h2 className="mb-4 text-2xl font-bold">Form Builder</h2>
        <form onSubmit={createForm} className="space-y-3">
          <input className="input" value={builder.name} onChange={(event) => setBuilder({ ...builder, name: event.target.value })} />
          <input className="input" value={builder.category} onChange={(event) => setBuilder({ ...builder, category: event.target.value })} />
          <textarea className="input" placeholder="Description" value={builder.description} onChange={(event) => setBuilder({ ...builder, description: event.target.value })} />
          <textarea className="input font-mono text-xs" rows={12} value={builder.schema} onChange={(event) => setBuilder({ ...builder, schema: event.target.value })} />
          <button className="btn w-full">Save Form Definition</button>
        </form>
      </div>}
      <div className="card">
        <h3 className="font-semibold">Available Forms</h3>
        <div className="mt-3 space-y-2">
          {forms.map((form) => <button key={form.id} className={`block w-full rounded-lg border p-3 text-left ${selected?.id === form.id ? 'border-blue-600 bg-blue-50' : ''}`} onClick={() => setSelected(form)}>
            {form.name}
            <span className="block text-xs text-slate-500">{form.category}</span>
          </button>)}
        </div>
      </div>
    </section>
    <section className="space-y-6">
      <div className="card">
        <h2 className="mb-2 text-2xl font-bold">{selected?.name || 'Select a form'}</h2>
        {message && <p className="mb-4 rounded-lg bg-green-50 p-3 text-sm text-green-700">{message}</p>}
        {selected ? <DynamicFormRenderer schema={{ fields: selected.fields }} onSubmit={submit} /> : <p>No forms available.</p>}
      </div>
      <div className="card">
        <h3 className="mb-4 text-xl font-bold">Recent Form Submissions</h3>
        <div className="space-y-3">
          {submissions.map((submission) => <article className="rounded-2xl border border-slate-200 p-4" key={submission.id}>
            <div className="flex items-center justify-between gap-3">
              <div>
                <p className="font-semibold">{submission.formName}</p>
                <p className="text-xs text-slate-500">{submission.submittedByName}</p>
              </div>
              <span className={`badge ${submission.qaStatus === 'APPROVED' ? 'bg-emerald-100 text-emerald-700' : submission.qaStatus === 'REJECTED' ? 'bg-red-100 text-red-700' : 'bg-amber-100 text-amber-700'}`}>{submission.qaStatus}</span>
            </div>
            <pre className="mt-3 overflow-x-auto rounded-xl bg-slate-950 p-3 text-xs text-slate-100">{JSON.stringify(submission.payload, null, 2)}</pre>
          </article>)}
        </div>
      </div>
    </section>
  </div>;
}
