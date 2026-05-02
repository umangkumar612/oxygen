import { useEffect, useState } from 'react';
import { Bar, BarChart, CartesianGrid, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import client from '../api/client';

export default function Dashboard() {
  const [data, setData] = useState(null);

  useEffect(() => {
    client.get('/dashboard').then((response) => setData(response.data));
  }, []);

  if (!data) return <p>Loading dashboard...</p>;

  const bars = [
    { name: 'Patients', value: data.patientRecords },
    { name: 'Dynamic Forms', value: data.dynamicRecords },
    { name: 'QA Reviews', value: data.qaReviews }
  ];

  return <div className="space-y-6">
    <div>
      <p className="text-sm font-semibold uppercase tracking-[0.25em] text-blue-700">Operational Snapshot</p>
      <h2 className="mt-2 text-3xl font-bold">EPRS Intelligence Dashboard</h2>
    </div>
    <div className="grid gap-4 md:grid-cols-4">
      <Metric label="Total Records" value={data.totalRecords} />
      <Metric label="Patient Records" value={data.patientRecords} />
      <Metric label="QA Reviews" value={data.qaReviews} />
      <Metric label="Organizations" value={data.organizations} />
    </div>
    <div className="grid gap-6 lg:grid-cols-2">
      <div className="card h-80">
        <h3 className="mb-4 font-semibold">Clinical Volume</h3>
        <ResponsiveContainer>
          <BarChart data={bars}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="name" />
            <YAxis allowDecimals={false} />
            <Tooltip />
            <Bar dataKey="value" fill="#2563eb" />
          </BarChart>
        </ResponsiveContainer>
      </div>
      <div className="card h-80">
        <h3 className="mb-4 font-semibold">QA Status</h3>
        <ResponsiveContainer>
          <PieChart>
            <Pie data={data.qaStatus} dataKey="value" nameKey="name" outerRadius={95} label>
              {data.qaStatus.map((_, index) => <Cell key={index} fill={['#16a34a', '#dc2626', '#f59e0b', '#2563eb'][index % 4]} />)}
            </Pie>
            <Tooltip />
          </PieChart>
        </ResponsiveContainer>
      </div>
    </div>
    <div className="card h-96">
      <h3 className="mb-4 font-semibold">Organization Activity</h3>
      <ResponsiveContainer>
        <BarChart data={data.organizationStats}>
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis dataKey="name" />
          <YAxis allowDecimals={false} />
          <Tooltip />
          <Bar dataKey="patients" fill="#0f766e" />
          <Bar dataKey="forms" fill="#f97316" />
        </BarChart>
      </ResponsiveContainer>
    </div>
  </div>;
}

function Metric({ label, value }) {
  return <div className="card">
    <p className="text-sm text-slate-500">{label}</p>
    <p className="mt-2 text-3xl font-bold">{value}</p>
  </div>;
}
