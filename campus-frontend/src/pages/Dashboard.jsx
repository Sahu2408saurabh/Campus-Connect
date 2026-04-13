import React from 'react';
import { Link } from 'react-router-dom';
import useAuthStore from '../store/authStore';
import { 
  BookOpenIcon, 
  CalendarIcon, 
  ChatBubbleLeftRightIcon,
  ShoppingBagIcon,
  BriefcaseIcon,
  AcademicCapIcon,
  ExclamationTriangleIcon
} from '@heroicons/react/24/outline';

const Dashboard = () => {
  const { user } = useAuthStore();

  const features = [
    { name: 'Study Notes', icon: BookOpenIcon, href: '/notes', color: 'bg-blue-500', description: 'Access study materials' },
    { name: 'Events', icon: CalendarIcon, href: '/events', color: 'bg-green-500', description: 'Campus events & activities' },
    { name: 'Chat', icon: ChatBubbleLeftRightIcon, href: '/chat', color: 'bg-purple-500', description: 'Connect with peers' },
    { name: 'Marketplace', icon: ShoppingBagIcon, href: '/marketplace', color: 'bg-orange-500', description: 'Buy & sell items' },
    { name: 'Jobs', icon: BriefcaseIcon, href: '/jobs', color: 'bg-red-500', description: 'Internships & jobs' },
    { name: 'Complaints', icon: ExclamationTriangleIcon, href: '/complaints', color: 'bg-yellow-500', description: 'Raise concerns' },
  ];

  const stats = [
    { label: 'Notes Shared', value: '245', change: '+12%' },
    { label: 'Events This Month', value: '8', change: '+2' },
    { label: 'Active Chats', value: '156', change: '+23%' },
    { label: 'Jobs Posted', value: '42', change: '+5' },
  ];

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <div className="bg-gradient-to-r from-primary-600 to-primary-800 text-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
          <div className="flex justify-between items-center">
            <div>
              <h1 className="text-3xl font-bold">Welcome back, {user?.fullName?.split(' ')[0]}! 👋</h1>
              <p className="mt-2 text-primary-100">Here's what's happening on campus today.</p>
            </div>
            <div className="flex items-center space-x-4">
              <div className="text-right">
                <p className="text-sm text-primary-100">{user?.department || 'Student'}</p>
                <p className="text-xs text-primary-200">Semester {user?.semester || 'N/A'}</p>
              </div>
              <img
                src={user?.profilePicture || `https://ui-avatars.com/api/?name=${user?.fullName}&background=ffffff&color=3b82f6`}
                alt="Profile"
                className="w-12 h-12 rounded-full border-2 border-white"
              />
            </div>
          </div>
        </div>
      </div>

      {/* Stats */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 -mt-8">
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          {stats.map((stat, index) => (
            <div key={index} className="bg-white rounded-xl shadow-sm p-6">
              <p className="text-sm text-gray-600">{stat.label}</p>
              <p className="text-2xl font-bold text-gray-900 mt-1">{stat.value}</p>
              <p className="text-sm text-green-600 mt-2">{stat.change} from last month</p>
            </div>
          ))}
        </div>
      </div>

      {/* Quick Actions */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <h2 className="text-2xl font-bold text-gray-900 mb-6">Quick Access</h2>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {features.map((feature) => (
            <Link
              key={feature.name}
              to={feature.href}
              className="group bg-white rounded-xl shadow-sm hover:shadow-lg transition-all duration-200 overflow-hidden"
            >
              <div className="p-6">
                <div className={`w-12 h-12 ${feature.color} rounded-lg flex items-center justify-center mb-4`}>
                  <feature.icon className="w-6 h-6 text-white" />
                </div>
                <h3 className="text-lg font-semibold text-gray-900 mb-2">{feature.name}</h3>
                <p className="text-gray-600">{feature.description}</p>
              </div>
              <div className="px-6 py-3 bg-gray-50 border-t group-hover:bg-gray-100 transition-colors">
                <span className="text-sm text-primary-600">Access →</span>
              </div>
            </Link>
          ))}
        </div>
      </div>

      {/* Recent Activity */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pb-12">
        <div className="bg-white rounded-xl shadow-sm p-6">
          <h2 className="text-xl font-bold text-gray-900 mb-4">Recent Activity</h2>
          <div className="space-y-4">
            {[1, 2, 3].map((_, i) => (
              <div key={i} className="flex items-center space-x-4 p-4 hover:bg-gray-50 rounded-lg transition-colors">
                <div className="w-10 h-10 bg-primary-100 rounded-full flex items-center justify-center">
                  <AcademicCapIcon className="w-5 h-5 text-primary-600" />
                </div>
                <div className="flex-1">
                  <p className="text-gray-900">New notes uploaded for Data Structures</p>
                  <p className="text-sm text-gray-500">2 hours ago</p>
                </div>
                <button className="text-primary-600 hover:text-primary-700 text-sm">View</button>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;