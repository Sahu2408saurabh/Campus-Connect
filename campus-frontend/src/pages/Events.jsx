import React, { useState, useEffect } from 'react';
import { eventAPI } from '../services/eventService';
import useAuthStore from '../store/authStore';
import toast from 'react-hot-toast';
import { CalendarIcon, MapPinIcon, UserGroupIcon, CurrencyRupeeIcon } from '@heroicons/react/24/outline';

const Events = () => {
  const [events, setEvents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showRegisterModal, setShowRegisterModal] = useState(false);
  const [selectedEvent, setSelectedEvent] = useState(null);
  const { user } = useAuthStore();
  
  // Check if user is admin
  const isAdmin = user?.roles?.includes('ADMIN');
  
  const [formData, setFormData] = useState({
    title: '', description: '', location: '', startDateTime: '',
    endDateTime: '', eventType: 'TECHNICAL', department: '',
    maxParticipants: '', organizerName: '', organizerEmail: '',
    registrationFee: 0, contactNumber: ''
  });
  
  const [registerData, setRegisterData] = useState({
    fullName: user?.fullName || '',
    email: user?.email || '',
    phoneNumber: '',
    enrollmentNumber: user?.enrollmentNumber || '',
    department: user?.department || '',
    semester: user?.semester || '',
    collegeName: '',
    paymentMethod: 'OFFLINE',
    transactionId: ''
  });

  useEffect(() => {
    fetchEvents();
  }, []);

  const fetchEvents = async () => {
    try {
      const response = await eventAPI.getAllEvents();
      setEvents(response.data.content || []);
    } catch (error) {
      console.error('Fetch events error:', error);
      toast.error('Failed to load events');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateEvent = async (e) => {
    e.preventDefault();
    try {
      await eventAPI.createEvent(formData);
      toast.success('Event created successfully!');
      setShowCreateModal(false);
      setFormData({
        title: '', description: '', location: '', startDateTime: '',
        endDateTime: '', eventType: 'TECHNICAL', department: '',
        maxParticipants: '', organizerName: '', organizerEmail: '',
        registrationFee: 0, contactNumber: ''
      });
      fetchEvents();
    } catch (error) {
      console.error('Create event error:', error);
      toast.error(error.response?.data || 'Failed to create event');
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    try {
      await eventAPI.registerForEvent(selectedEvent.id, registerData);
      toast.success('Registration successful!');
      setShowRegisterModal(false);
      setRegisterData({
        fullName: user?.fullName || '',
        email: user?.email || '',
        phoneNumber: '',
        enrollmentNumber: user?.enrollmentNumber || '',
        department: user?.department || '',
        semester: user?.semester || '',
        collegeName: '',
        paymentMethod: 'OFFLINE',
        transactionId: ''
      });
      fetchEvents();
    } catch (error) {
      console.error('Register error:', error);
      toast.error(error.response?.data || 'Registration failed');
    }
  };

  const openRegisterModal = (event) => {
    setSelectedEvent(event);
    setShowRegisterModal(true);
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="w-12 h-12 border-4 border-primary-600 border-t-transparent rounded-full animate-spin"></div>
      </div>
    );
  }

  return (
    <div className="py-8">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        {/* Header */}
        <div className="flex justify-between items-center mb-8">
          <div>
            <h1 className="text-3xl font-bold text-gray-900">Campus Events</h1>
            <p className="text-gray-600 mt-1">Discover and register for events</p>
          </div>
          {isAdmin && (
            <button
              onClick={() => setShowCreateModal(true)}
              className="bg-primary-600 text-white px-6 py-2 rounded-lg hover:bg-primary-700 transition-colors"
            >
              + Create Event
            </button>
          )}
        </div>

        {/* Events Grid */}
        {events.length === 0 ? (
          <div className="text-center py-12">
            <CalendarIcon className="w-16 h-16 text-gray-400 mx-auto mb-4" />
            <h3 className="text-lg font-medium text-gray-900">No events yet</h3>
            <p className="text-gray-500 mt-1">Check back later for upcoming events!</p>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {events.map((event) => (
              <div key={event.id} className="bg-white rounded-xl shadow-sm hover:shadow-md transition-shadow overflow-hidden">
                <div className="p-6">
                  <div className="flex items-center justify-between mb-3">
                    <span className={`px-2 py-1 text-xs rounded-full ${
                      event.eventType === 'TECHNICAL' ? 'bg-blue-100 text-blue-700' :
                      event.eventType === 'CULTURAL' ? 'bg-purple-100 text-purple-700' :
                      event.eventType === 'SPORTS' ? 'bg-green-100 text-green-700' :
                      'bg-orange-100 text-orange-700'
                    }`}>
                      {event.eventType}
                    </span>
                    {event.registrationFee > 0 && (
                      <span className="text-green-600 font-semibold">₹{event.registrationFee}</span>
                    )}
                  </div>
                  
                  <h3 className="text-xl font-semibold text-gray-900 mb-2">{event.title}</h3>
                  <p className="text-gray-600 text-sm mb-4 line-clamp-2">{event.description}</p>
                  
                  <div className="space-y-2 text-sm text-gray-500">
                    <div className="flex items-center">
                      <CalendarIcon className="w-4 h-4 mr-2" />
                      {event.startDateTime ? new Date(event.startDateTime).toLocaleDateString() : 'TBA'}
                    </div>
                    <div className="flex items-center">
                      <MapPinIcon className="w-4 h-4 mr-2" />
                      {event.location}
                    </div>
                    <div className="flex items-center">
                      <UserGroupIcon className="w-4 h-4 mr-2" />
                      {event.currentParticipants || 0}/{event.maxParticipants || '∞'} registered
                    </div>
                  </div>
                  
                  <button
                    onClick={() => openRegisterModal(event)}
                    disabled={event.registered}
                    className={`mt-4 w-full py-2 rounded-lg transition-colors ${
                      event.registered
                        ? 'bg-gray-100 text-gray-500 cursor-not-allowed'
                        : 'bg-primary-600 text-white hover:bg-primary-700'
                    }`}
                  >
                    {event.registered ? 'Registered' : 'Register Now'}
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}

        {/* Create Event Modal (Admin Only) */}
        {showCreateModal && isAdmin && (
          <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4 overflow-y-auto">
            <div className="bg-white rounded-xl max-w-2xl w-full p-6 max-h-screen overflow-y-auto">
              <h2 className="text-2xl font-bold mb-4">Create Event</h2>
              <form onSubmit={handleCreateEvent} className="space-y-4">
                <input
                  type="text"
                  placeholder="Event Title *"
                  value={formData.title}
                  onChange={(e) => setFormData({...formData, title: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                  required
                />
                <textarea
                  placeholder="Description"
                  value={formData.description}
                  onChange={(e) => setFormData({...formData, description: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                  rows="3"
                />
                <input
                  type="text"
                  placeholder="Location *"
                  value={formData.location}
                  onChange={(e) => setFormData({...formData, location: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                  required
                />
                <div className="grid grid-cols-2 gap-4">
                  <input
                    type="datetime-local"
                    placeholder="Start Date"
                    value={formData.startDateTime}
                    onChange={(e) => setFormData({...formData, startDateTime: e.target.value})}
                    className="w-full p-2 border rounded-lg"
                    required
                  />
                  <input
                    type="datetime-local"
                    placeholder="End Date"
                    value={formData.endDateTime}
                    onChange={(e) => setFormData({...formData, endDateTime: e.target.value})}
                    className="w-full p-2 border rounded-lg"
                  />
                </div>
                <select
                  value={formData.eventType}
                  onChange={(e) => setFormData({...formData, eventType: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                >
                  <option value="TECHNICAL">Technical</option>
                  <option value="CULTURAL">Cultural</option>
                  <option value="SPORTS">Sports</option>
                  <option value="WORKSHOP">Workshop</option>
                  <option value="SEMINAR">Seminar</option>
                </select>
                <input
                  type="text"
                  placeholder="Department (Optional)"
                  value={formData.department}
                  onChange={(e) => setFormData({...formData, department: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                />
                <input
                  type="number"
                  placeholder="Max Participants"
                  value={formData.maxParticipants}
                  onChange={(e) => setFormData({...formData, maxParticipants: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                />
                <input
                  type="text"
                  placeholder="Organizer Name"
                  value={formData.organizerName}
                  onChange={(e) => setFormData({...formData, organizerName: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                />
                <input
                  type="email"
                  placeholder="Organizer Email"
                  value={formData.organizerEmail}
                  onChange={(e) => setFormData({...formData, organizerEmail: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                />
                <input
                  type="number"
                  placeholder="Registration Fee"
                  value={formData.registrationFee}
                  onChange={(e) => setFormData({...formData, registrationFee: parseFloat(e.target.value)})}
                  className="w-full p-2 border rounded-lg"
                />
                <input
                  type="text"
                  placeholder="Contact Number"
                  value={formData.contactNumber}
                  onChange={(e) => setFormData({...formData, contactNumber: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                />
                <div className="flex gap-3 mt-6">
                  <button
                    type="button"
                    onClick={() => setShowCreateModal(false)}
                    className="flex-1 bg-gray-200 text-gray-700 py-2 rounded-lg"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    className="flex-1 bg-primary-600 text-white py-2 rounded-lg"
                  >
                    Create Event
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}

        {/* Register Modal */}
        {showRegisterModal && selectedEvent && (
          <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4 overflow-y-auto">
            <div className="bg-white rounded-xl max-w-md w-full p-6">
              <h2 className="text-2xl font-bold mb-2">Register for Event</h2>
              <p className="text-gray-600 mb-4">{selectedEvent.title}</p>
              
              <form onSubmit={handleRegister} className="space-y-4">
                <input
                  type="text"
                  placeholder="Full Name *"
                  value={registerData.fullName}
                  onChange={(e) => setRegisterData({...registerData, fullName: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                  required
                />
                <input
                  type="email"
                  placeholder="Email *"
                  value={registerData.email}
                  onChange={(e) => setRegisterData({...registerData, email: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                  required
                />
                <input
                  type="tel"
                  placeholder="Phone Number * (10 digits)"
                  value={registerData.phoneNumber}
                  onChange={(e) => setRegisterData({...registerData, phoneNumber: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                  required
                  pattern="[0-9]{10}"
                />
                <input
                  type="text"
                  placeholder="Enrollment Number"
                  value={registerData.enrollmentNumber}
                  onChange={(e) => setRegisterData({...registerData, enrollmentNumber: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                />
                <input
                  type="text"
                  placeholder="Department"
                  value={registerData.department}
                  onChange={(e) => setRegisterData({...registerData, department: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                />
                <select
                  value={registerData.semester}
                  onChange={(e) => setRegisterData({...registerData, semester: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                >
                  <option value="">Select Semester</option>
                  {[1,2,3,4,5,6,7,8].map(s => (
                    <option key={s} value={s}>Semester {s}</option>
                  ))}
                </select>
                <input
                  type="text"
                  placeholder="College Name"
                  value={registerData.collegeName}
                  onChange={(e) => setRegisterData({...registerData, collegeName: e.target.value})}
                  className="w-full p-2 border rounded-lg"
                />
                
                {selectedEvent.registrationFee > 0 && (
                  <>
                    <select
                      value={registerData.paymentMethod}
                      onChange={(e) => setRegisterData({...registerData, paymentMethod: e.target.value})}
                      className="w-full p-2 border rounded-lg"
                    >
                      <option value="OFFLINE">Pay at Venue (Offline)</option>
                      <option value="ONLINE">Dummy Payment (Online)</option>
                    </select>
                    
                    {registerData.paymentMethod === 'ONLINE' && (
                      <input
                        type="text"
                        placeholder="Transaction ID (DUMMY-XXXXX)"
                        value={registerData.transactionId}
                        onChange={(e) => setRegisterData({...registerData, transactionId: e.target.value})}
                        className="w-full p-2 border rounded-lg"
                      />
                    )}
                  </>
                )}
                
                <div className="bg-blue-50 p-3 rounded-lg mt-2">
                  <p className="text-sm text-blue-800">
                    <strong>Registration Fee:</strong> ₹{selectedEvent.registrationFee || 0}
                  </p>
                  {selectedEvent.registrationFee > 0 && registerData.paymentMethod === 'OFFLINE' && (
                    <p className="text-xs text-blue-600 mt-1">Pay at the event venue</p>
                  )}
                  {selectedEvent.registrationFee > 0 && registerData.paymentMethod === 'ONLINE' && (
                    <p className="text-xs text-blue-600 mt-1">Dummy payment - No actual transaction</p>
                  )}
                </div>
                
                <div className="flex gap-3 mt-6">
                  <button
                    type="button"
                    onClick={() => setShowRegisterModal(false)}
                    className="flex-1 bg-gray-200 text-gray-700 py-2 rounded-lg"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    className="flex-1 bg-primary-600 text-white py-2 rounded-lg"
                  >
                    Confirm Registration
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default Events;