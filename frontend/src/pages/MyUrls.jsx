import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import urlService from '../services/url.service';
import { API_CONFIG } from '../config/api.config';
import { 
  FiLink, 
  FiEye, 
  FiCopy, 
  FiExternalLink, 
  FiTrash2,
  FiCheckCircle,
  FiXCircle,
  FiPlus
} from 'react-icons/fi';
import toast from 'react-hot-toast';

const MyUrls = () => {
  const [urls, setUrls] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchUrls();
  }, []);

  const fetchUrls = async () => {
    try {
      setLoading(true);
      const response = await urlService.getMyUrls();
      if (response.success) {
        setUrls(response.data);
      }
    } catch (error) {
      toast.error('Failed to load URLs');
    } finally {
      setLoading(false);
    }
  };

  const copyToClipboard = (shortCode) => {
    const fullUrl = `${API_CONFIG.SHORT_URL_BASE}/${shortCode}`;
    navigator.clipboard.writeText(fullUrl);
    toast.success('Link copied to clipboard!');
  };

  const handleDeactivate = async (id) => {
    if (!confirm('Are you sure you want to deactivate this URL?')) return;

    try {
      const response = await urlService.deactivateUrl(id);
      if (response.success) {
        toast.success('URL deactivated successfully');
        fetchUrls();
      }
    } catch (error) {
      toast.error('Failed to deactivate URL');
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
    <div className="space-y-6 animate-fade-in">
      {/* Header */}
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold text-gray-800">My URLs</h1>
          <p className="text-gray-600 mt-1">Manage and track your shortened URLs</p>
        </div>
        <Link to="/app/urls/create" className="btn-primary flex items-center gap-2">
          <FiPlus />
          Create New
        </Link>
      </div>

      {/* URLs List */}
      {urls.length === 0 ? (
        <div className="bg-white rounded-2xl shadow-md p-12 text-center">
          <FiLink className="text-6xl text-gray-300 mx-auto mb-4" />
          <h3 className="text-xl font-semibold text-gray-800 mb-2">
            No URLs Created Yet
          </h3>
          <p className="text-gray-600 mb-6">
            Create your first short URL and start tracking clicks!
          </p>
          <Link to="/app/urls/create" className="btn-primary inline-flex items-center gap-2">
            <FiPlus />
            Create Your First URL
          </Link>
        </div>
      ) : (
        <div className="grid gap-4">
          {urls.map((url) => (
            <div
              key={url.id}
              className="bg-white rounded-xl shadow-md p-6 hover:shadow-lg transition-shadow"
            >
              <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
                {/* URL Info */}
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2 mb-2">
                    <h3 className="text-lg font-semibold text-gray-800 truncate">
                      {url.title || url.originalUrl}
                    </h3>
                    {url.isActive ? (
                      <FiCheckCircle className="text-green-500 flex-shrink-0" />
                    ) : (
                      <FiXCircle className="text-red-500 flex-shrink-0" />
                    )}
                  </div>

                  <div className="flex flex-col sm:flex-row sm:items-center gap-2 text-sm">
                    <div className="flex items-center gap-2 text-blue-600 font-medium">
                      <FiLink className="flex-shrink-0" />
                      <span className="truncate">
                        {API_CONFIG.SHORT_URL_BASE.replace('http://', '')}/{url.shortCode}
                      </span>
                    </div>
                    <span className="hidden sm:block text-gray-400">→</span>
                    <a
                      href={url.originalUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="text-gray-600 hover:text-gray-800 truncate flex items-center gap-1"
                    >
                      {url.originalUrl}
                      <FiExternalLink className="flex-shrink-0" />
                    </a>
                  </div>

                  <div className="flex items-center gap-4 mt-3 text-sm text-gray-500">
                    <span className="flex items-center gap-1">
                      <FiEye />
                      {url.clickCount} clicks
                    </span>
                    <span>
                      Created: {new Date(url.createdAt).toLocaleDateString()}
                    </span>
                    {url.expiresAt && (
                      <span>
                        Expires: {new Date(url.expiresAt).toLocaleDateString()}
                      </span>
                    )}
                  </div>
                </div>

                {/* Actions */}
                <div className="flex items-center gap-2">
                  <button
                    onClick={() => copyToClipboard(url.shortCode)}
                    className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
                    title="Copy to clipboard"
                  >
                    <FiCopy className="text-gray-600" />
                  </button>
                  <Link
                    to={`/app/urls/${url.id}/analytics`}
                    className="px-4 py-2 bg-blue-100 text-blue-600 rounded-lg hover:bg-blue-200 transition-colors font-medium"
                  >
                    Analytics
                  </Link>
                  {url.isActive && (
                    <button
                      onClick={() => handleDeactivate(url.id)}
                      className="p-2 hover:bg-red-100 rounded-lg transition-colors"
                      title="Deactivate"
                    >
                      <FiTrash2 className="text-red-600" />
                    </button>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default MyUrls;

