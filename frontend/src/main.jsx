import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer } from 'recharts';
import { api } from './api/client';
import './style.css';

function App() {
  const [stocks, setStocks] = useState([]);
  const [strategies, setStrategies] = useState([]);
  const [results, setResults] = useState([]);
  const [message, setMessage] = useState('');
  const [strategyForm, setStrategyForm] = useState({
    name: 'MA Crossover 5/20', description: '단기 이동평균이 장기 이동평균을 상향 돌파하면 매수, 하향 돌파하면 매도', shortWindow: 5, longWindow: 20, initialCash: 1000000
  });
  const [backtestForm, setBacktestForm] = useState({ stockId: '', strategyId: '', startDate: '2024-01-01', endDate: '2024-03-31' });

  const load = async () => {
    const [stockRes, strategyRes, resultRes] = await Promise.all([
      api.get('/stocks'), api.get('/strategies'), api.get('/backtests')
    ]);
    setStocks(stockRes.data);
    setStrategies(strategyRes.data);
    setResults(resultRes.data);
    setBacktestForm((prev) => ({ ...prev, stockId: stockRes.data[0]?.id || '', strategyId: strategyRes.data[0]?.id || '' }));
  };

  useEffect(() => { load().catch(() => setMessage('백엔드 연결을 확인해주세요.')); }, []);

  const createStrategy = async (e) => {
    e.preventDefault();
    await api.post('/strategies', strategyForm);
    setMessage('전략이 등록되었습니다.');
    await load();
  };

  const runBacktest = async (e) => {
    e.preventDefault();
    const payload = { ...backtestForm, stockId: Number(backtestForm.stockId), strategyId: Number(backtestForm.strategyId) };
    await api.post('/backtests/run', payload);
    setMessage('백테스트가 완료되었습니다.');
    await load();
  };

  const chartData = results.map((r) => ({ name: `${r.strategyName}-${r.stockSymbol}`, return: Number(r.totalReturnPercent) }));

  return <main>
    <header>
      <p className="eyebrow">Portfolio Project</p>
      <h1>Stock Backtest Platform</h1>
      <p>CSV 주가 데이터 기반 이동평균 전략 백테스트 플랫폼</p>
    </header>

    {message && <div className="notice">{message}</div>}

    <section className="grid">
      <form className="card" onSubmit={createStrategy}>
        <h2>전략 등록</h2>
        <input value={strategyForm.name} onChange={e => setStrategyForm({...strategyForm, name:e.target.value})} />
        <textarea value={strategyForm.description} onChange={e => setStrategyForm({...strategyForm, description:e.target.value})} />
        <label>단기 이동평균<input type="number" value={strategyForm.shortWindow} onChange={e => setStrategyForm({...strategyForm, shortWindow:Number(e.target.value)})} /></label>
        <label>장기 이동평균<input type="number" value={strategyForm.longWindow} onChange={e => setStrategyForm({...strategyForm, longWindow:Number(e.target.value)})} /></label>
        <label>초기 투자금<input type="number" value={strategyForm.initialCash} onChange={e => setStrategyForm({...strategyForm, initialCash:Number(e.target.value)})} /></label>
        <button>전략 저장</button>
      </form>

      <form className="card" onSubmit={runBacktest}>
        <h2>백테스트 실행</h2>
        <select value={backtestForm.stockId} onChange={e => setBacktestForm({...backtestForm, stockId:e.target.value})}>
          {stocks.map(s => <option key={s.id} value={s.id}>{s.symbol} - {s.name}</option>)}
        </select>
        <select value={backtestForm.strategyId} onChange={e => setBacktestForm({...backtestForm, strategyId:e.target.value})}>
          {strategies.map(s => <option key={s.id} value={s.id}>{s.name}</option>)}
        </select>
        <label>시작일<input type="date" value={backtestForm.startDate} onChange={e => setBacktestForm({...backtestForm, startDate:e.target.value})} /></label>
        <label>종료일<input type="date" value={backtestForm.endDate} onChange={e => setBacktestForm({...backtestForm, endDate:e.target.value})} /></label>
        <button>실행</button>
      </form>
    </section>

    <section className="card wide">
      <h2>수익률 결과</h2>
      <div className="chart">
        <ResponsiveContainer width="100%" height={260}>
          <BarChart data={chartData}><XAxis dataKey="name" /><YAxis /><Tooltip /><Bar dataKey="return" /></BarChart>
        </ResponsiveContainer>
      </div>
      <table>
        <thead><tr><th>전략</th><th>종목</th><th>기간</th><th>최종자산</th><th>수익률</th><th>MDD</th><th>매매횟수</th></tr></thead>
        <tbody>{results.map(r => <tr key={r.resultId}>
          <td>{r.strategyName}</td><td>{r.stockSymbol}</td><td>{r.startDate}~{r.endDate}</td><td>{Number(r.finalAsset).toLocaleString()}</td><td>{r.totalReturnPercent}%</td><td>{r.maxDrawdownPercent}%</td><td>{r.tradeCount}</td>
        </tr>)}</tbody>
      </table>
    </section>
  </main>;
}

createRoot(document.getElementById('root')).render(<App />);
