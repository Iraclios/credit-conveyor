import { Navigate, Route, Routes } from 'react-router-dom';
import { Layout } from './components/Layout';
import { LoanPage } from './pages/LoanPage';

const App = () => {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/loan" element={<LoanPage />} />
        <Route path="*" element={<Navigate to="/loan" replace />} />
      </Route>
    </Routes>
  );
};

export default App;
