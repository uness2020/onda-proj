import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { ToastContainer } from 'react-toastify';
import 'bootstrap/dist/css/bootstrap.min.css';
import 'bootstrap-icons/font/bootstrap-icons.css';
import 'react-toastify/dist/ReactToastify.css';

import { AuthProvider } from './contexts/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import Navbar from './components/Navbar';
import Sidebar from './components/Sidebar';
import Footer from './components/Footer';
import Login from './pages/Login';
import SignupTechnicienForm from './components/auth/SignupForm';
import Dashboard from './pages/Dashboard';
import Equipment from './pages/Equipment';
import Categories from './pages/Categories';
import Messagerie from './pages/Messagerie';
import Forum from './pages/Forum';
import NewForum from './pages/NewForum';
import Users from './pages/Users';
import Reports from './pages/Reports';
import Profile from './pages/Profile';
import MyEquipment from './pages/MyEquipment';
import './App.css';

function App() {
  return (
    <AuthProvider>
      <Router>
        <div className="App">
          <Routes>
            <Route path="/login" element={<Login />} />
            <Route path="/signup" element={<SignupTechnicienForm />} />
            <Route path="/*" element={
              <ProtectedRoute>
                <div className="d-flex flex-column" style={{ 
                  minHeight: '100vh',
                  backgroundImage: 'url(/images/building-background.jpg)',
                  backgroundSize: 'cover',
                  backgroundPosition: 'center',
                  backgroundRepeat: 'no-repeat'
                }}>
                  <div className="d-flex flex-grow-1">
                    <Sidebar />
                    <div className="flex-grow-1 d-flex flex-column">
                      <Navbar />
                      <main className="main-content p-4 flex-grow-1" style={{
                        backgroundColor: 'rgba(255, 255, 255, 0.45)',
                        marginTop: '10px',
                        marginRight: '10px',
                        marginBottom: '10px',
                        marginLeft: '250px',
                        borderRadius: '8px',
                        boxShadow: '0 4px 6px rgba(0, 0, 0, 0.1)'
                      }}>
                        <Routes>
                          <Route path="/" element={<Navigate to="/dashboard" />} />
                          <Route path="/dashboard" element={<Dashboard />} />
                          <Route path="/equipment" element={<Equipment />} />
                          <Route path="/my-equipment" element={<MyEquipment />} />
                          <Route path="/categories" element={<Categories />} />
                          <Route path="/messagerie" element={<Messagerie />} />
                          <Route path="/messagerie/new" element={<NewForum />} />
                          <Route path="/messagerie/forum/:id" element={<Forum />} />
                          <Route path="/users" element={<Users />} />
                          <Route path="/reports" element={<Reports />} />
                          <Route path="/profile" element={<Profile />} />
                        </Routes>
                      </main>
                    </div>
                  </div>
                  <Footer />
                </div>
              </ProtectedRoute>
            } />
          </Routes>
          <ToastContainer
            position="top-right"
            autoClose={5000}
            hideProgressBar={false}
            newestOnTop={false}
            closeOnClick
            rtl={false}
            pauseOnFocusLoss
            draggable
            pauseOnHover
          />
        </div>
      </Router>
    </AuthProvider>
  );
}

export default App;
