import React, { useState, useEffect } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import useAuthStore from '../store/authStore';
import { 
  HomeIcon, 
  BookOpenIcon, 
  CalendarIcon, 
  ChatBubbleLeftRightIcon,
  ShoppingBagIcon,
  BriefcaseIcon,
  ArrowRightOnRectangleIcon,
  UserCircleIcon,
  ShieldCheckIcon,
  Bars3Icon,
  XMarkIcon
} from '@heroicons/react/24/outline';

const Navbar = () => {
  const { user, logout, isAuthenticated } = useAuthStore();
  const navigate = useNavigate();
  const location = useLocation();
  const [isMobileMenuOpen, setIsMobileMenuOpen] = useState(false);
  const [isAdmin, setIsAdmin] = useState(false);

  useEffect(() => {
    // Check if user has admin role
    if (user && user.roles) {
      setIsAdmin(user.roles.includes('ADMIN'));
    }
  }, [user]);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const navItems = [
    { name: 'Dashboard', path: '/dashboard', icon: HomeIcon },
    { name: 'Notes', path: '/notes', icon: BookOpenIcon },
    { name: 'Events', path: '/events', icon: CalendarIcon },
    { name: 'Chat', path: '/chat', icon: ChatBubbleLeftRightIcon },
    { name: 'Marketplace', path: '/marketplace', icon: ShoppingBagIcon },
    { name: 'Jobs', path: '/jobs', icon: BriefcaseIcon },
  ];

  // Add admin nav item if user is admin
  if (isAdmin) {
    navItems.push({ name: 'Admin', path: '/admin', icon: ShieldCheckIcon });
  }

  const isActive = (path) => {
    return location.pathname === path;
  };

  return (
    <nav className="bg-white shadow-md sticky top-0 z-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between h-16">
          {/* Logo and Desktop Navigation */}
          <div className="flex items-center">
            <Link to="/dashboard" className="flex items-center space-x-2">
              <div className="w-8 h-8 bg-gradient-to-r from-primary-600 to-primary-800 rounded-lg flex items-center justify-center">
                <span className="text-white font-bold text-lg">C</span>
              </div>
              <span className="text-xl font-bold bg-gradient-to-r from-primary-600 to-primary-800 bg-clip-text text-transparent hidden sm:block">
                CampusConnect
              </span>
            </Link>
            
            {/* Desktop Navigation Links */}
            <div className="hidden md:flex ml-10 space-x-1">
              {navItems.map((item) => (
                <Link
                  key={item.path}
                  to={item.path}
                  className={`flex items-center px-3 py-2 text-sm font-medium rounded-md transition-all duration-200 ${
                    isActive(item.path)
                      ? item.name === 'Admin' 
                        ? 'bg-pink-100 text-pink-700'
                        : 'bg-primary-50 text-primary-700'
                      : item.name === 'Admin'
                        ? 'text-gray-600 hover:bg-pink-50 hover:text-pink-600'
                        : 'text-gray-600 hover:bg-gray-50 hover:text-primary-600'
                  }`}
                >
                  <item.icon className={`w-5 h-5 mr-1.5 ${
                    isActive(item.path) && item.name === 'Admin' ? 'text-pink-700' : ''
                  }`} />
                  {item.name}
                </Link>
              ))}
            </div>
          </div>
          
          {/* User Menu - Desktop */}
          <div className="hidden md:flex items-center space-x-4">
            <div className="flex items-center space-x-3">
              <div className="text-right">
                <p className="text-sm font-medium text-gray-900">{user?.fullName?.split(' ')[0] || 'User'}</p>
                <p className="text-xs text-gray-500">{user?.email}</p>
              </div>
              <div className="relative">
                <img
                  src={user?.profilePicture || `https://ui-avatars.com/api/?name=${user?.fullName || 'User'}&background=3b82f6&color=fff&rounded=true&bold=true`}
                  alt="Profile"
                  className="w-10 h-10 rounded-full object-cover border-2 border-primary-100 cursor-pointer hover:border-primary-300 transition-all"
                />
              </div>
            </div>
            <button
              onClick={handleLogout}
              className="flex items-center text-gray-600 hover:text-red-600 transition-colors duration-200 px-3 py-2 rounded-md hover:bg-red-50"
            >
              <ArrowRightOnRectangleIcon className="w-5 h-5" />
              <span className="ml-1 text-sm font-medium">Logout</span>
            </button>
          </div>

          {/* Mobile Menu Button */}
          <div className="flex md:hidden items-center">
            <button
              onClick={() => setIsMobileMenuOpen(!isMobileMenuOpen)}
              className="text-gray-600 hover:text-gray-900 focus:outline-none"
            >
              {isMobileMenuOpen ? (
                <XMarkIcon className="w-6 h-6" />
              ) : (
                <Bars3Icon className="w-6 h-6" />
              )}
            </button>
          </div>
        </div>

        {/* Mobile Menu */}
        {isMobileMenuOpen && (
          <div className="md:hidden py-4 border-t border-gray-100">
            <div className="space-y-1">
              {navItems.map((item) => (
                <Link
                  key={item.path}
                  to={item.path}
                  onClick={() => setIsMobileMenuOpen(false)}
                  className={`flex items-center px-4 py-3 text-base font-medium rounded-lg transition-all ${
                    isActive(item.path)
                      ? item.name === 'Admin'
                        ? 'bg-pink-100 text-pink-700'
                        : 'bg-primary-50 text-primary-700'
                      : item.name === 'Admin'
                        ? 'text-gray-600 hover:bg-pink-50'
                        : 'text-gray-600 hover:bg-gray-50'
                  }`}
                >
                  <item.icon className="w-5 h-5 mr-3" />
                  {item.name}
                </Link>
              ))}
              <div className="border-t border-gray-100 pt-3 mt-3">
                <div className="flex items-center px-4 py-3">
                  <img
                    src={user?.profilePicture || `https://ui-avatars.com/api/?name=${user?.fullName || 'User'}&background=3b82f6&color=fff`}
                    alt="Profile"
                    className="w-10 h-10 rounded-full mr-3"
                  />
                  <div className="flex-1">
                    <p className="text-sm font-medium text-gray-900">{user?.fullName}</p>
                    <p className="text-xs text-gray-500">{user?.email}</p>
                  </div>
                </div>
                <button
                  onClick={() => {
                    handleLogout();
                    setIsMobileMenuOpen(false);
                  }}
                  className="flex items-center w-full px-4 py-3 text-base font-medium text-red-600 hover:bg-red-50 rounded-lg transition-all"
                >
                  <ArrowRightOnRectangleIcon className="w-5 h-5 mr-3" />
                  Logout
                </button>
              </div>
            </div>
          </div>
        )}
      </div>
    </nav>
  );
};

export default Navbar;