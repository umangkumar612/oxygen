import { useEffect, useState } from 'react';
import client from '../api/client';

const empty = {
  patient: { name: '', age: '', gender: 'Female', contact: '' },
  transport: { pickupLocation: '', destination: '', unitNumber: '', incidentTime: '' },
  medicalHistory: '',
  diagnosis: '',
  treatmentProvided: '',
  medications: []
};

export default function Patients() {
  const [records, setRecords] = useState([]);
  const [form, setForm] = useState(empty);
  const [editing, setEditing] = useState(null);
  const [medication, setMedication] = useState('');

  const load = () => client.get('/patients').then((response) => setRecords(response.data));

  useEffect(() => {
    load();
  }, []);

  async function save(event) {
    event.preventDefault();
    const payload = { ...form, patient: { ...form.patient, age: Number(form.patient.age) } };
    if (editing) {
      await client.put(`/patients/${editing}`, payload);
    } else {
      await client.post('/patients', payload);
    }
    setEditing(null);
    setForm(empty);
    setMedication('');
    load();
  }

  function edit(record) {
    setEditing(record.id);
    setForm(record);
  }

  async function remove(id) {
    await client.delete(`/patients/${id}`);
    load();
  }

  function addMedication() {
    if (!medication.trim()) return;
    setForm({ ...form, medications: [...(form.medications || []), medication.trim()] });
    setMedication('');
  }

  return <div className="grid gap-6 xl:grid-cols-[420px_1fr]">
    <section className="card">
      <h2 className="mb-4 text-2xl font-bold">{editing ? 'Update' : 'Create'} Patient Record</h2>
      <form onSubmit={save} className="space-y-3">
        <input required className="input" placeholder="Patient name" value={form.patient.name} onChange={(event) => setForm({ ...form, patient: { ...form.patient, name: event.target.value } })} />
        <input required className="input" type="number" placeholder="Age" value={form.patient.age} onChange={(event) => setForm({ ...form, patient: { ...form.patient, age: event.target.value } })} />
        <select className="input" value={form.patient.gender} onChange={(event) => setForm({ ...form, patient: { ...form.patient, gender: event.target.value } })}>
          <option>Female</option>
          <option>Male</option>
          <option>Other</option>
        </select>
        <input className="input" placeholder="Contact" value={form.patient.contact} onChange={(event) => setForm({ ...form, patient: { ...form.patient, contact: event.target.value } })} />
        <input className="input" placeholder="Pickup location" value={form.transport.pickupLocation} onChange={(event) => setForm({ ...form, transport: { ...form.transport, pickupLocation: event.target.value } })} />
        <input className="input" placeholder="Destination" value={form.transport.destination} onChange={(event) => setForm({ ...form, transport: { ...form.transport, destination: event.target.value } })} />
        <input className="input" placeholder="Unit number" value={form.transport.unitNumber || ''} onChange={(event) => setForm({ ...form, transport: { ...form.transport, unitNumber: event.target.value } })} />
        <input className="input" type="datetime-local" value={form.transport.incidentTime || ''} onChange={(event) => setForm({ ...form, transport: { ...form.transport, incidentTime: event.target.value } })} />
        <textarea className="input" placeholder="Medical history" value={form.medicalHistory} onChange={(event) => setForm({ ...form, medicalHistory: event.target.value })} />
        <textarea required className="input" placeholder="Diagnosis" value={form.diagnosis} onChange={(event) => setForm({ ...form, diagnosis: event.target.value })} />
        <textarea className="input" placeholder="Treatment provided" value={form.treatmentProvided} onChange={(event) => setForm({ ...form, treatmentProvided: event.target.value })} />
        <div className="flex gap-2">
          <input className="input" placeholder="Medication" value={medication} onChange={(event) => setMedication(event.target.value)} />
          <button className="btn" type="button" onClick={addMedication}>Add</button>
        </div>
        <div className="flex flex-wrap gap-2">
          {(form.medications || []).map((item, index) => <button key={`${item}-${index}`} type="button" className="badge bg-slate-100 text-slate-700" onClick={() => setForm({ ...form, medications: form.medications.filter((_, itemIndex) => itemIndex !== index) })}>{item} ×</button>)}
        </div>
        <button className="btn w-full">Save Record</button>
      </form>
    </section>
    <section className="card overflow-x-auto">
      <h2 className="mb-4 text-2xl font-bold">Patient Records</h2>
      <table className="w-full text-left text-sm">
        <thead>
          <tr className="border-b">
            <th className="py-2">Patient</th>
            <th>Diagnosis</th>
            <th>QA</th>
            <th>Transport</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {records.map((record) => <tr key={record.id} className="border-b align-top">
            <td className="py-3 font-medium">{record.patient?.name}<span className="block text-xs text-slate-500">{record.patient?.gender}, {record.patient?.age}</span></td>
            <td>{record.diagnosis}</td>
            <td><span className={`badge ${record.qaStatus === 'APPROVED' ? 'bg-emerald-100 text-emerald-700' : record.qaStatus === 'REJECTED' ? 'bg-red-100 text-red-700' : 'bg-amber-100 text-amber-700'}`}>{record.qaStatus}</span></td>
            <td>{record.transport?.pickupLocation}<span className="block text-xs text-slate-500">{record.transport?.unitNumber || 'No unit'}</span></td>
            <td className="space-x-2">
              <button className="text-blue-600" onClick={() => edit(record)}>Edit</button>
              <button className="text-red-600" onClick={() => remove(record.id)}>Delete</button>
            </td>
          </tr>)}
        </tbody>
      </table>
    </section>
  </div>;
}
