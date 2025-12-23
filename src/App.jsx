import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import Header from './components/Header';
import ProtectedRoute from './components/ProtectedRoute';
import Login from './pages/Login';
import Register from './pages/Register';
import Home from './pages/Home';
import WorkbookDetail from './pages/WorkbookDetail';
import CreateWorkbook from './pages/CreateWorkbook';
import EditWorkbook from './pages/EditWorkbook';
import CreateWorkplace from './pages/CreateWorkplace';
import EditWorkplace from './pages/EditWorkplace';
import ShareWorkbook from './pages/ShareWorkbook';

function App() {
  const { isAuthenticated } = useAuth();

  return (
    <Router>
      <Header />
      <Routes>
        <Route path="/login" element={isAuthenticated ? <Navigate to="/workbooks" /> : <Login />} />
        <Route path="/register" element={isAuthenticated ? <Navigate to="/workbooks" /> : <Register />} />

        <Route element={<ProtectedRoute />}>
          <Route path="/" element={<Navigate to="/workbooks" />} />
          <Route path="/workbooks" element={<Home />} />
          <Route path="/workbooks/new" element={<CreateWorkbook />} />
          <Route path="/workbooks/:id" element={<WorkbookDetail />} />
          <Route path="/workbooks/:id/edit" element={<EditWorkbook />} />
          <Route path="/workbooks/:workbookId/workplaces/new" element={<CreateWorkplace />} />
          <Route path="/workbooks/:workbookId/workplaces/:workplaceId/edit" element={<EditWorkplace />} />
          <Route path="/workbooks/:workbookId/share" element={<ShareWorkbook />} />
        </Route>

        {/* Catch-all for unknown routes */}
        <Route path="*" element={<Navigate to="/workbooks" />} />
      </Routes>
    </Router>
  );
}

export default App;