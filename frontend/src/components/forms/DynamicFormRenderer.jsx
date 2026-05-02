import { useState } from 'react';

export default function DynamicFormRenderer({ schema, onSubmit }) {
  const [values, setValues] = useState({});
  const fields = schema?.fields || [];
  const set = (name, value) => setValues((current) => ({ ...current, [name]: value }));

  function submit(e) {
    e.preventDefault();
    onSubmit(values);
  }

  return <form onSubmit={submit} className="space-y-4">
    {fields.map((field) => <Field key={field.name} field={field} value={values[field.name]} onChange={set} />)}
    <button className="btn">Submit Form</button>
  </form>;
}

function Field({ field, value, onChange }) {
  if (field.type === 'section') return <fieldset className="rounded-xl border p-4"><legend className="px-2 font-semibold">{field.label}</legend>{field.fields?.map(child => <Field key={child.name} field={child} value={value?.[child.name]} onChange={(name, val) => onChange(field.name, { ...(value || {}), [name]: val })} />)}</fieldset>;
  const common = { required: field.required, value: value || '', onChange: e => onChange(field.name, e.target.value), className: 'input', placeholder: field.placeholder || field.label };
  return <label className="block"><span className="mb-1 block text-sm font-medium">{field.label}{field.required && ' *'}</span>{renderInput(field, common, value, onChange)}</label>;
}

function renderInput(field, common, value, onChange) {
  if (field.type === 'textarea') return <textarea {...common} rows={4} />;
  if (field.type === 'select') return <select {...common}><option value="">Select</option>{field.options?.map(opt => <option key={opt} value={opt}>{opt}</option>)}</select>;
  if (field.type === 'checkbox') return <input type="checkbox" checked={!!value} onChange={e => onChange(field.name, e.target.checked)} className="h-5 w-5" />;
  return <input {...common} type={field.type || 'text'} min={field.min} max={field.max} />;
}
