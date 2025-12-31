import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import urlService from '../services/url.service';
import { FiLink, FiType, FiCalendar, FiSave } from 'react-icons/fi';
import toast from 'react-hot-toast';

const CreateUrl = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [formData, setFormData] = useState({
    originalUrl: '',
    customAlias: '',
    title: '',
    expirationDays: '',
  });

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      const data = {
        originalUrl: formData.originalUrl,
        ...(formData.customAlias && { customAlias: formData.customAlias }),
        ...(formData.title && { title: formData.title }),
        ...(formData.expirationDays && { expirationDays: parseInt(formData.expirationDays) }),
      };

      const response = await urlService.createShortUrl(data);
      
      if (response.success) {
        toast.success('Short URL created successfully!');
        navigate('/app/urls');
      }
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to create short URL';
      toast.error(message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-2xl mx-auto animate-fade-in">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-800 mb-2">Create Short URL</h1>
        <p className="text-gray-600">Shorten your long URL and track its performance</p>
      </div>

      <div className="bg-white rounded-2xl shadow-xl p-8">
        <form onSubmit={handleSubmit} className="space-y-6">
          {/* Original URL */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Original URL *
            </label>
            <div className="relative">
              <FiLink className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
              <input
                type="url"
                name="originalUrl"
                value={formData.originalUrl}
                onChange={handleChange}
                className="input-field pl-10"
                placeholder="https://example.com/very-long-url"
                required
              />
            </div>
            <p className="text-xs text-gray-500 mt-1">Enter the full URL you want to shorten</p>
          </div>

          {/* Title (Optional) */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Title (Optional)
            </label>
            <div className="relative">
              <FiType className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
              <input
                type="text"
                name="title"
                value={formData.title}
                onChange={handleChange}
                className="input-field pl-10"
                placeholder="My Awesome Link"
              />
            </div>
            <p className="text-xs text-gray-500 mt-1">A friendly name to identify your link</p>
          </div>

          {/* Custom Alias (Optional) */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Custom Alias (Optional)
            </label>
            <div className="relative">
              <span className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 text-sm">
                short.ly/
              </span>
              <input
                type="text"
                name="customAlias"
                value={formData.customAlias}
                onChange={handleChange}
                className="input-field pl-20"
                placeholder="my-custom-link"
                pattern="[a-zA-Z0-9-_]+"
              />
            </div>
            <p className="text-xs text-gray-500 mt-1">
              Letters, numbers, hyphens and underscores only
            </p>
          </div>

          {/* Expiration Days (Optional) */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Expiration Days (Optional)
            </label>
            <div className="relative">
              <FiCalendar className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
              <input
                type="number"
                name="expirationDays"
                value={formData.expirationDays}
                onChange={handleChange}
                className="input-field pl-10"
                placeholder="30"
                min="1"
              />
            </div>
            <p className="text-xs text-gray-500 mt-1">
              Number of days before the link expires (default: 30 days)
            </p>
          </div>

          {/* Submit Button */}
          <div className="flex gap-4">
            <button
              type="button"
              onClick={() => navigate('/app/urls')}
              className="btn-secondary flex-1"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={loading}
              className="btn-primary flex-1 flex items-center justify-center gap-2"
            >
              {loading ? (
                <div className="w-5 h-5 spinner border-2"></div>
              ) : (
                <>
                  <FiSave />
                  <span>Create Short URL</span>
                </>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default CreateUrl;

