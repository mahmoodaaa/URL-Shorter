import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import userService from '../services/user.service';
import urlService from '../services/url.service';
import { 
  FiLink, 
  FiTrendingUp, 
  FiEye, 
  FiPlus,
  FiActivity,
  FiClock,
  FiCheckCircle,
  FiXCircle
} from 'react-icons/fi';
import toast from 'react-hot-toast';

const Dashboard = () => {
  const { user } = useAuth();
  const [loading, setLoading] = useState(true);
  const [stats, setStats] = useState(null);
  const [recentUrls, setRecentUrls] = useState([]);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      setLoading(true);
      const [profileResponse, urlsResponse] = await Promise.all([
        userService.getProfile(),
        urlService.getMyUrls(),
      ]);

      if (profileResponse.success) {
        setStats(profileResponse.data.stats);
      }

      if (urlsResponse.success) {
        // Get last 5 URLs
        setRecentUrls(urlsResponse.data.slice(0, 5));
      }
    } catch (error) {
      toast.error('Failed to load dashboard data');
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="w-12 h-12 spinner"></div>
      </div>
    );
  }

  return (
    <div className="space-y-8 animate-fade-in">
      {/* Welcome Section */}
      <div className="bg-gradient-to-r from-blue-600 to-purple-600 rounded-2xl p-8 text-white">
        <h1 className="text-3xl font-bold mb-2">
          Welcome back, {user?.fullName}! 👋
        </h1>
        <p className="text-blue-100 mb-6">
          Here's what's happening with your URLs today
        </p>
        <Link to="/app/urls/create" className="inline-flex items-center gap-2 bg-white text-blue-600 px-6 py-3 rounded-lg font-semibold hover:bg-blue-50 transition-colors">
          <FiPlus />
          Create New Short URL
        </Link>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {/* Total URLs */}
        <div className="bg-white rounded-xl shadow-md p-6 card-hover">
          <div className="flex items-center justify-between mb-4">
            <div className="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center">
              <FiLink className="text-blue-600 text-xl" />
            </div>
            <span className="text-sm text-gray-500">Total URLs</span>
          </div>
          <h3 className="text-3xl font-bold text-gray-800">
            {stats?.totalUrls || 0}
          </h3>
          <p className="text-sm text-gray-500 mt-2">All time</p>
        </div>

        {/* Active URLs */}
        <div className="bg-white rounded-xl shadow-md p-6 card-hover">
          <div className="flex items-center justify-between mb-4">
            <div className="w-12 h-12 bg-green-100 rounded-lg flex items-center justify-center">
              <FiCheckCircle className="text-green-600 text-xl" />
            </div>
            <span className="text-sm text-gray-500">Active</span>
          </div>
          <h3 className="text-3xl font-bold text-gray-800">
            {stats?.activeUrls || 0}
          </h3>
          <p className="text-sm text-gray-500 mt-2">Currently active</p>
        </div>

        {/* Total Clicks */}
        <div className="bg-white rounded-xl shadow-md p-6 card-hover">
          <div className="flex items-center justify-between mb-4">
            <div className="w-12 h-12 bg-purple-100 rounded-lg flex items-center justify-center">
              <FiEye className="text-purple-600 text-xl" />
            </div>
            <span className="text-sm text-gray-500">Total Clicks</span>
          </div>
          <h3 className="text-3xl font-bold text-gray-800">
            {stats?.totalClicks || 0}
          </h3>
          <p className="text-sm text-gray-500 mt-2">All time clicks</p>
        </div>

        {/* This Month */}
        <div className="bg-white rounded-xl shadow-md p-6 card-hover">
          <div className="flex items-center justify-between mb-4">
            <div className="w-12 h-12 bg-orange-100 rounded-lg flex items-center justify-center">
              <FiActivity className="text-orange-600 text-xl" />
            </div>
            <span className="text-sm text-gray-500">This Month</span>
          </div>
          <h3 className="text-3xl font-bold text-gray-800">
            {stats?.urlsCreatedThisMonth || 0}
          </h3>
          <p className="text-sm text-gray-500 mt-2">New URLs</p>
        </div>
      </div>

      {/* Recent Activity */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Quick Stats */}
        <div className="bg-white rounded-xl shadow-md p-6">
          <h3 className="text-lg font-semibold mb-4 flex items-center gap-2">
            <FiClock className="text-blue-600" />
            Quick Stats
          </h3>
          <div className="space-y-4">
            <div className="flex justify-between items-center">
              <span className="text-gray-600">Today</span>
              <span className="font-semibold text-gray-800">
                {stats?.urlsCreatedToday || 0} URLs
              </span>
            </div>
            <div className="flex justify-between items-center">
              <span className="text-gray-600">This Week</span>
              <span className="font-semibold text-gray-800">
                {stats?.urlsCreatedThisWeek || 0} URLs
              </span>
            </div>
            <div className="flex justify-between items-center">
              <span className="text-gray-600">Inactive URLs</span>
              <span className="font-semibold text-gray-800">
                {stats?.inactiveUrls || 0}
              </span>
            </div>
          </div>
        </div>

        {/* Recent URLs */}
        <div className="lg:col-span-2 bg-white rounded-xl shadow-md p-6">
          <div className="flex justify-between items-center mb-4">
            <h3 className="text-lg font-semibold flex items-center gap-2">
              <FiTrendingUp className="text-blue-600" />
              Recent URLs
            </h3>
            <Link to="/app/urls" className="text-blue-600 hover:text-blue-700 text-sm font-medium">
              View All
            </Link>
          </div>

          {recentUrls.length === 0 ? (
            <div className="text-center py-8 text-gray-500">
              <FiLink className="text-4xl mx-auto mb-2 opacity-50" />
              <p>No URLs created yet</p>
              <Link to="/app/urls/create" className="text-blue-600 hover:text-blue-700 text-sm mt-2 inline-block">
                Create your first URL
              </Link>
            </div>
          ) : (
            <div className="space-y-3">
              {recentUrls.map((url) => (
                <div
                  key={url.id}
                  className="flex items-center justify-between p-3 rounded-lg hover:bg-gray-50 transition-colors"
                >
                  <div className="flex-1 min-w-0">
                    <p className="font-medium text-gray-800 truncate">
                      {url.title || url.originalUrl}
                    </p>
                    <div className="flex items-center gap-2 mt-1">
                      <span className="text-sm text-gray-500 truncate">
                        {url.shortCode}
                      </span>
                      {url.isActive ? (
                        <FiCheckCircle className="text-green-500 text-sm" />
                      ) : (
                        <FiXCircle className="text-red-500 text-sm" />
                      )}
                    </div>
                  </div>
                  <div className="flex items-center gap-4 ml-4">
                    <div className="text-right">
                      <p className="text-sm font-semibold text-gray-800">
                        {url.clickCount}
                      </p>
                      <p className="text-xs text-gray-500">clicks</p>
                    </div>
                    <Link
                      to={`/app/urls/${url.id}/analytics`}
                      className="text-blue-600 hover:text-blue-700 text-sm font-medium"
                    >
                      View
                    </Link>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default Dashboard;

