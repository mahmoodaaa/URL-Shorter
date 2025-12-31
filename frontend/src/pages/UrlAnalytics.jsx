import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import urlService from '../services/url.service';
import { API_CONFIG } from '../config/api.config';
import { 
  FiArrowLeft,
  FiLink, 
  FiEye, 
  FiCalendar,
  FiMapPin,
  FiMonitor,
  FiExternalLink,
  FiCopy
} from 'react-icons/fi';
import toast from 'react-hot-toast';

const UrlAnalytics = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [url, setUrl] = useState(null);
  const [analytics, setAnalytics] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (id) {
      fetchUrlAnalytics();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const fetchUrlAnalytics = async () => {
    try {
      setLoading(true);
      
      // Fetch URL details
      const urlResponse = await urlService.getUrlById(id);
      console.log('URL Response:', urlResponse);
      
      if (urlResponse.success) {
        setUrl(urlResponse.data);
      } else {
        toast.error('Failed to load URL details');
        return;
      }
      
      // Fetch analytics (optional - might not exist yet)
      try {
        const analyticsResponse = await urlService.getUrlAnalytics(id);
        console.log('Analytics Response:', analyticsResponse);
        
        if (analyticsResponse.success) {
          setAnalytics(analyticsResponse.data);
        }
      } catch (analyticsError) {
        console.warn('No analytics data yet:', analyticsError);
        setAnalytics(null);
      }
      
    } catch (error) {
      console.error('Error loading analytics:', error);
      toast.error(error.response?.data?.message || 'Failed to load analytics');
    } finally {
      setLoading(false);
    }
  };

  const copyToClipboard = (text) => {
    navigator.clipboard.writeText(text);
    toast.success('Link copied to clipboard!');
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="w-12 h-12 spinner"></div>
      </div>
    );
  }

  if (!url) {
    return (
      <div className="text-center py-12">
        <p className="text-gray-500">URL not found</p>
        <button onClick={() => navigate('/app/urls')} className="btn-primary mt-4">
          Back to My URLs
        </button>
      </div>
    );
  }

  const shortUrl = `${API_CONFIG.SHORT_URL_BASE}/${url.shortCode}`;

  // Extract analytics data (from UrlAnalyticsSummaryResponse)
  const countryStats = analytics?.clicksByCountry || {};
  const deviceStats = analytics?.clicksByDevice || {};
  const recentClicks = analytics?.recentClicks || [];

  return (
    <div className="space-y-8 animate-fade-in">
      {/* Back Button */}
      <button
        onClick={() => navigate('/app/urls')}
        className="flex items-center gap-2 text-gray-600 hover:text-gray-800 transition-colors"
      >
        <FiArrowLeft />
        <span>Back to My URLs</span>
      </button>

      {/* URL Info Card */}
      <div className="bg-gradient-to-r from-blue-600 to-purple-600 rounded-2xl p-8 text-white">
        <h1 className="text-3xl font-bold mb-2">
          {url.title || 'Untitled Link'}
        </h1>
        <div className="flex flex-col md:flex-row md:items-center gap-4 mt-4">
          <div className="flex items-center gap-2">
            <FiLink />
            <a
              href={shortUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="text-blue-100 hover:text-white underline"
            >
              {shortUrl}
            </a>
            <button
              onClick={() => copyToClipboard(shortUrl)}
              className="p-1 hover:bg-white/20 rounded transition-colors"
            >
              <FiCopy />
            </button>
          </div>
          <span className="hidden md:block">→</span>
          <a
            href={url.originalUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="text-blue-100 hover:text-white underline flex items-center gap-1 truncate"
          >
            {url.originalUrl}
            <FiExternalLink />
          </a>
        </div>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="bg-white rounded-xl shadow-md p-6">
          <div className="flex items-center justify-between mb-2">
            <h3 className="text-sm font-medium text-gray-500">Total Clicks</h3>
            <FiEye className="text-blue-600" />
          </div>
          <p className="text-3xl font-bold text-gray-800">{url.clickCount}</p>
        </div>

        <div className="bg-white rounded-xl shadow-md p-6">
          <div className="flex items-center justify-between mb-2">
            <h3 className="text-sm font-medium text-gray-500">Created</h3>
            <FiCalendar className="text-green-600" />
          </div>
          <p className="text-lg font-semibold text-gray-800">
            {new Date(url.createdAt).toLocaleDateString()}
          </p>
        </div>

        <div className="bg-white rounded-xl shadow-md p-6">
          <div className="flex items-center justify-between mb-2">
            <h3 className="text-sm font-medium text-gray-500">
              {url.expiresAt ? 'Expires' : 'Status'}
            </h3>
            <FiCalendar className="text-purple-600" />
          </div>
          <p className="text-lg font-semibold text-gray-800">
            {url.expiresAt 
              ? new Date(url.expiresAt).toLocaleDateString() 
              : url.isActive ? 'Active' : 'Inactive'}
          </p>
        </div>
      </div>

      {/* Analytics Details */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Geographic Distribution */}
        <div className="bg-white rounded-2xl shadow-xl p-6">
          <div className="flex items-center gap-2 mb-4">
            <FiMapPin className="text-blue-600 text-xl" />
            <h2 className="text-xl font-bold text-gray-800">Geographic Distribution</h2>
          </div>
          <div className="space-y-3">
            {Object.keys(countryStats).length === 0 ? (
              <p className="text-gray-500 text-center py-8">No click data yet</p>
            ) : (
              Object.entries(countryStats)
                .sort(([, a], [, b]) => b - a)
                .map(([country, count]) => (
                  <div key={country} className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                    <span className="font-medium text-gray-700">{country}</span>
                    <span className="text-blue-600 font-semibold">{count} clicks</span>
                  </div>
                ))
            )}
          </div>
        </div>

        {/* Device Distribution */}
        <div className="bg-white rounded-2xl shadow-xl p-6">
          <div className="flex items-center gap-2 mb-4">
            <FiMonitor className="text-purple-600 text-xl" />
            <h2 className="text-xl font-bold text-gray-800">Device Distribution</h2>
          </div>
          <div className="space-y-3">
            {Object.keys(deviceStats).length === 0 ? (
              <p className="text-gray-500 text-center py-8">No click data yet</p>
            ) : (
              Object.entries(deviceStats)
                .sort(([, a], [, b]) => b - a)
                .map(([device, count]) => (
                  <div key={device} className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                    <span className="font-medium text-gray-700">{device}</span>
                    <span className="text-purple-600 font-semibold">{count} clicks</span>
                  </div>
                ))
            )}
          </div>
        </div>
      </div>

      {/* Recent Clicks Table */}
      {recentClicks.length > 0 && (
        <div className="bg-white rounded-2xl shadow-xl overflow-hidden">
          <div className="p-6 border-b border-gray-200">
            <h2 className="text-xl font-bold text-gray-800">Recent Clicks</h2>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                    Date
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                    Country
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                    City
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                    Device
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                    Browser
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-200">
                {recentClicks.slice(0, 10).map((item, index) => (
                  <tr key={index} className="hover:bg-gray-50">
                    <td className="px-6 py-4 text-sm text-gray-900">
                      {new Date(item.clickedAt).toLocaleString()}
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-900">
                      {item.country || 'Unknown'}
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-900">
                      {item.city || 'Unknown'}
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-900">
                      {item.deviceType || 'Unknown'}
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-900">
                      {item.browser || 'Unknown'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
};

export default UrlAnalytics;

