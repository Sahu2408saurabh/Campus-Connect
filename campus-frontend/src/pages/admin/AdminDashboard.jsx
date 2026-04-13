import React, { useState, useEffect } from 'react';
import { adminAPI } from '../../services/adminService';
import toast from 'react-hot-toast';
import { 
  UsersIcon, 
  DocumentTextIcon, 
  CalendarIcon, 
  ExclamationTriangleIcon,
  CheckCircleIcon,
  TrashIcon,
  EyeIcon
} from '@heroicons/react/24/outline';

const AdminDashboard = () => {
  const [stats, setStats] = useState({
    totalUsers: 0,
    totalNotes: 0,
    totalEvents: 0,
    totalComplaints: 0,
    pendingComplaints: 0,
    totalRegistrations: 0
  });
  
  const [users, setUsers] = useState([]);
  const [notes, setNotes] = useState([]);
  const [complaints, setComplaints] = useState([]);
  const [events, setEvents] = useState([]);
  const [activeTab, setActiveTab] = useState('overview');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchAllData();
  }, []);

  const fetchAllData = async () => {
    setLoading(true);
    try {
      console.log("Fetching admin data...");
      
      const [statsRes, usersRes, notesRes, complaintsRes, eventsRes] = await Promise.all([
        adminAPI.getStats(),
        adminAPI.getAllUsers(),
        adminAPI.getAllNotes(),
        adminAPI.getAllComplaints(),
        adminAPI.getAllEvents()
      ]);
      
      console.log("Stats:", statsRes.data);
      console.log("Users:", usersRes.data);
      console.log("Notes:", notesRes.data);
      console.log("Complaints:", complaintsRes.data);
      console.log("Events:", eventsRes.data);
      
      setStats(statsRes.data);
      setUsers(usersRes.data || []);
      setNotes(notesRes.data || []);
      setComplaints(complaintsRes.data || []);
      setEvents(eventsRes.data || []);
      
      toast.success('Admin data loaded!');
    } catch (error) {
      console.error('Error fetching admin data:', error);
      toast.error('Failed to load admin data: ' + (error.response?.data || error.message));
    } finally {
      setLoading(false);
    }
  };

  const handleApproveNote = async (noteId) => {
    try {
      await adminAPI.approveNote(noteId);
      toast.success('Note approved!');
      fetchAllData();
    } catch (error) {
      toast.error('Failed to approve note');
    }
  };

  const handleDeleteNote = async (noteId) => {
    if (window.confirm('Are you sure you want to delete this note?')) {
      try {
        await adminAPI.deleteNote(noteId);
        toast.success('Note deleted!');
        fetchAllData();
      } catch (error) {
        toast.error('Failed to delete note');
      }
    }
  };

  const handleResolveComplaint = async (complaintId) => {
    try {
      await adminAPI.resolveComplaint(complaintId);
      toast.success('Complaint resolved!');
      fetchAllData();
    } catch (error) {
      toast.error('Failed to resolve complaint');
    }
  };

  const handleToggleUserStatus = async (userId, currentStatus) => {
    try {
      await adminAPI.toggleUserStatus(userId, !currentStatus);
      toast.success(`User ${!currentStatus ? 'activated' : 'deactivated'}!`);
      fetchAllData();
    } catch (error) {
      toast.error('Failed to update user status');
    }
  };

  const statCards = [
    { title: 'Total Users', value: stats.totalUsers, icon: UsersIcon, color: 'bg-pink-500' },
    { title: 'Total Notes', value: stats.totalNotes, icon: DocumentTextIcon, color: 'bg-purple-500' },
    { title: 'Total Events', value: stats.totalEvents, icon: CalendarIcon, color: 'bg-rose-500' },
    { title: 'Pending Complaints', value: stats.pendingComplaints, icon: ExclamationTriangleIcon, color: 'bg-orange-500' },
  ];

  if (loading) {
    return (
      <div className="flex justify-center items-center h-96">
        <div className="w-12 h-12 border-4 border-pink-600 border-t-transparent rounded-full animate-spin"></div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-pink-50 via-rose-50 to-purple-50">
      <div className="py-8">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          {/* Admin Header */}
          <div className="mb-8">
            <h1 className="text-3xl font-bold bg-gradient-to-r from-pink-600 to-purple-600 bg-clip-text text-transparent">
              Admin Dashboard
            </h1>
            <p className="text-gray-600 mt-1">Manage campus platform</p>
            <button 
              onClick={fetchAllData}
              className="mt-2 text-sm text-pink-600 hover:text-pink-700"
            >
              🔄 Refresh Data
            </button>
          </div>

          {/* Stats Grid */}
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
            {statCards.map((stat, index) => (
              <div key={index} className="bg-white rounded-xl shadow-sm p-6 border border-pink-100">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-gray-500">{stat.title}</p>
                    <p className="text-2xl font-bold text-gray-900 mt-1">{stat.value}</p>
                  </div>
                  <div className={`${stat.color} p-3 rounded-lg`}>
                    <stat.icon className="w-6 h-6 text-white" />
                  </div>
                </div>
              </div>
            ))}
          </div>

          {/* Tabs */}
          <div className="bg-white rounded-xl shadow-sm mb-8">
            <div className="border-b border-gray-200">
              <nav className="flex space-x-8 px-6 overflow-x-auto">
                {['overview', 'users', 'notes', 'complaints', 'events'].map((tab) => (
                  <button
                    key={tab}
                    onClick={() => setActiveTab(tab)}
                    className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors whitespace-nowrap ${
                      activeTab === tab
                        ? 'border-pink-500 text-pink-600'
                        : 'border-transparent text-gray-500 hover:text-gray-700'
                    }`}
                  >
                    {tab.charAt(0).toUpperCase() + tab.slice(1)}
                    {tab === 'users' && users.length > 0 && (
                      <span className="ml-2 px-2 py-0.5 text-xs bg-gray-100 rounded-full">{users.length}</span>
                    )}
                    {tab === 'notes' && notes.length > 0 && (
                      <span className="ml-2 px-2 py-0.5 text-xs bg-gray-100 rounded-full">{notes.length}</span>
                    )}
                    {tab === 'complaints' && complaints.length > 0 && (
                      <span className="ml-2 px-2 py-0.5 text-xs bg-gray-100 rounded-full">{complaints.length}</span>
                    )}
                  </button>
                ))}
              </nav>
            </div>

            <div className="p-6">
              {/* Overview Tab */}
              {activeTab === 'overview' && (
                <div>
                  <h3 className="text-lg font-semibold mb-4">Platform Overview</h3>
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div className="bg-pink-50 rounded-lg p-4">
                      <h4 className="font-semibold text-pink-800">Quick Stats</h4>
                      <div className="mt-2 space-y-2">
                        <div className="flex justify-between">
                          <span>Total Users:</span>
                          <span className="font-bold">{stats.totalUsers}</span>
                        </div>
                        <div className="flex justify-between">
                          <span>Total Notes:</span>
                          <span className="font-bold">{stats.totalNotes}</span>
                        </div>
                        <div className="flex justify-between">
                          <span>Total Events:</span>
                          <span className="font-bold">{stats.totalEvents}</span>
                        </div>
                        <div className="flex justify-between">
                          <span>Total Complaints:</span>
                          <span className="font-bold">{stats.totalComplaints}</span>
                        </div>
                      </div>
                    </div>
                    <div className="bg-purple-50 rounded-lg p-4">
                      <h4 className="font-semibold text-purple-800">Pending Actions</h4>
                      <div className="mt-2 space-y-2">
                        <div className="flex justify-between">
                          <span>Pending Notes:</span>
                          <span className="font-bold text-yellow-600">{notes.filter(n => !n.approved).length}</span>
                        </div>
                        <div className="flex justify-between">
                          <span>Pending Complaints:</span>
                          <span className="font-bold text-orange-600">{stats.pendingComplaints}</span>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              )}

              {/* Users Tab */}
              {activeTab === 'users' && (
                <div>
                  <h3 className="text-lg font-semibold mb-4">All Users ({users.length})</h3>
                  {users.length === 0 ? (
                    <p className="text-center text-gray-500 py-8">No users found</p>
                  ) : (
                    <div className="overflow-x-auto">
                      <table className="min-w-full divide-y divide-gray-200">
                        <thead className="bg-gray-50">
                          <tr>
                            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">User</th>
                            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Email</th>
                            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Department</th>
                            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
                            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Actions</th>
                          </tr>
                        </thead>
                        <tbody className="bg-white divide-y divide-gray-200">
                          {users.map((user) => (
                            <tr key={user.id}>
                              <td className="px-6 py-4 whitespace-nowrap">
                                <div className="flex items-center">
                                  <img 
                                    src={`https://ui-avatars.com/api/?name=${user.fullName}&background=ec4899&color=fff`}
                                    className="w-8 h-8 rounded-full mr-3"
                                    alt=""
                                  />
                                  <span className="font-medium text-gray-900">{user.fullName}</span>
                                </div>
                              </td>
                              <td className="px-6 py-4 whitespace-nowrap text-gray-600">{user.email}</td>
                              <td className="px-6 py-4 whitespace-nowrap text-gray-600">{user.department || '-'}</td>
                              <td className="px-6 py-4 whitespace-nowrap">
                                <span className={`px-2 py-1 text-xs rounded-full ${
                                  user.active ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
                                }`}>
                                  {user.active ? 'Active' : 'Inactive'}
                                </span>
                              </td>
                              <td className="px-6 py-4 whitespace-nowrap">
                                <button
                                  onClick={() => handleToggleUserStatus(user.id, user.active)}
                                  className={`text-sm font-medium ${
                                    user.active ? 'text-red-600 hover:text-red-800' : 'text-green-600 hover:text-green-800'
                                  }`}
                                >
                                  {user.active ? 'Deactivate' : 'Activate'}
                                </button>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </div>
              )}

              {/* Notes Tab */}
              {activeTab === 'notes' && (
                <div>
                  <h3 className="text-lg font-semibold mb-4">All Notes ({notes.length})</h3>
                  {notes.length === 0 ? (
                    <p className="text-center text-gray-500 py-8">No notes found</p>
                  ) : (
                    <div className="space-y-4">
                      {notes.map((note) => (
                        <div key={note.id} className="border rounded-lg p-4 hover:shadow-md transition-shadow">
                          <div className="flex justify-between items-start">
                            <div className="flex-1">
                              <h4 className="font-semibold text-gray-900">{note.title}</h4>
                              <p className="text-sm text-gray-500">By {note.user?.fullName || note.uploadedBy || 'Unknown'}</p>
                              <p className="text-sm text-gray-600 mt-1">{note.description?.substring(0, 100)}</p>
                              {note.approved ? (
                                <span className="inline-block mt-2 px-2 py-1 text-xs bg-green-100 text-green-700 rounded-full">Approved</span>
                              ) : (
                                <span className="inline-block mt-2 px-2 py-1 text-xs bg-yellow-100 text-yellow-700 rounded-full">Pending</span>
                              )}
                            </div>
                            <div className="flex gap-2 ml-4">
                              {!note.approved && (
                                <button
                                  onClick={() => handleApproveNote(note.id)}
                                  className="px-3 py-1 bg-green-500 text-white rounded-lg text-sm hover:bg-green-600"
                                >
                                  Approve
                                </button>
                              )}
                              <button
                                onClick={() => handleDeleteNote(note.id)}
                                className="px-3 py-1 bg-red-500 text-white rounded-lg text-sm hover:bg-red-600"
                              >
                                Delete
                              </button>
                            </div>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              {/* Complaints Tab */}
              {activeTab === 'complaints' && (
                <div>
                  <h3 className="text-lg font-semibold mb-4">All Complaints ({complaints.length})</h3>
                  {complaints.length === 0 ? (
                    <p className="text-center text-gray-500 py-8">No complaints found</p>
                  ) : (
                    <div className="space-y-4">
                      {complaints.map((complaint) => (
                        <div key={complaint.id} className="border rounded-lg p-4 hover:shadow-md transition-shadow">
                          <div className="flex justify-between items-start">
                            <div className="flex-1">
                              <div className="flex items-center gap-2 mb-2">
                                <span className={`px-2 py-1 text-xs rounded-full ${
                                  complaint.status === 'PENDING' ? 'bg-yellow-100 text-yellow-700' :
                                  complaint.status === 'RESOLVED' ? 'bg-green-100 text-green-700' :
                                  'bg-blue-100 text-blue-700'
                                }`}>
                                  {complaint.status || 'PENDING'}
                                </span>
                                <span className="text-xs text-gray-500">#{complaint.id}</span>
                              </div>
                              <h4 className="font-semibold text-gray-900">{complaint.title}</h4>
                              <p className="text-sm text-gray-600 mt-1">{complaint.description}</p>
                              <p className="text-xs text-gray-400 mt-2">By {complaint.userName || complaint.user?.fullName || 'Unknown'}</p>
                            </div>
                            {complaint.status !== 'RESOLVED' && (
                              <button
                                onClick={() => handleResolveComplaint(complaint.id)}
                                className="px-3 py-1 bg-pink-500 text-white rounded-lg text-sm hover:bg-pink-600 ml-4"
                              >
                                Mark Resolved
                              </button>
                            )}
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              {/* Events Tab */}
              {activeTab === 'events' && (
                <div>
                  <h3 className="text-lg font-semibold mb-4">All Events ({events.length})</h3>
                  {events.length === 0 ? (
                    <p className="text-center text-gray-500 py-8">No events found</p>
                  ) : (
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      {events.map((event) => (
                        <div key={event.id} className="border rounded-lg p-4 hover:shadow-md transition-shadow">
                          <h4 className="font-semibold text-gray-900">{event.title}</h4>
                          <p className="text-sm text-gray-500 mt-1">{event.location}</p>
                          <p className="text-sm text-gray-600 mt-1">{event.startDateTime ? new Date(event.startDateTime).toLocaleDateString() : 'TBA'}</p>
                          <div className="mt-2 flex justify-between items-center">
                            <span className={`px-2 py-1 text-xs rounded-full ${
                              event.isActive ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
                            }`}>
                              {event.isActive ? 'Active' : 'Inactive'}
                            </span>
                            <button
                              onClick={() => {
                                if (window.confirm('Delete this event?')) {
                                  adminAPI.deleteEvent(event.id).then(() => fetchAllData());
                                }
                              }}
                              className="text-red-500 hover:text-red-700"
                            >
                              <TrashIcon className="w-4 h-4" />
                            </button>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;