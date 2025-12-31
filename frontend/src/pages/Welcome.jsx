import { Link } from 'react-router-dom';
import { FiLink, FiArrowRight } from 'react-icons/fi';

const Welcome = () => {
  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 via-purple-50 to-pink-50 flex items-center justify-center p-4">
      <div className="max-w-4xl w-full text-center space-y-8 animate-fade-in">
        {/* Logo & Title */}
        <div className="space-y-4">
          <div className="w-20 h-20 bg-gradient-to-r from-blue-600 to-purple-600 rounded-2xl mx-auto flex items-center justify-center shadow-2xl">
            <FiLink className="text-white text-4xl" />
          </div>
          <h1 className="text-6xl font-bold gradient-text">
            URL Shortener
          </h1>
          <p className="text-xl text-gray-600 max-w-2xl mx-auto">
            Create short, memorable links in seconds. Track clicks, analyze traffic, and grow your business.
          </p>
        </div>

        {/* Features */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 max-w-3xl mx-auto">
          <div className="bg-white/80 backdrop-blur-sm rounded-xl p-6 shadow-lg">
            <div className="text-4xl mb-3">🚀</div>
            <h3 className="font-semibold text-gray-800 mb-2">Fast & Simple</h3>
            <p className="text-sm text-gray-600">Create short links instantly with custom aliases</p>
          </div>
          <div className="bg-white/80 backdrop-blur-sm rounded-xl p-6 shadow-lg">
            <div className="text-4xl mb-3">📊</div>
            <h3 className="font-semibold text-gray-800 mb-2">Detailed Analytics</h3>
            <p className="text-sm text-gray-600">Track clicks, locations, and device types</p>
          </div>
          <div className="bg-white/80 backdrop-blur-sm rounded-xl p-6 shadow-lg">
            <div className="text-4xl mb-3">🔒</div>
            <h3 className="font-semibold text-gray-800 mb-2">Secure & Reliable</h3>
            <p className="text-sm text-gray-600">Enterprise-grade security for your links</p>
          </div>
        </div>

        {/* CTA Buttons */}
        <div className="flex flex-col sm:flex-row gap-4 justify-center items-center pt-8">
          <Link
            to="/register"
            className="btn-primary text-lg px-8 py-4 flex items-center gap-2 shadow-2xl"
          >
            Get Started Free
            <FiArrowRight />
          </Link>
          <Link
            to="/login"
            className="text-lg px-8 py-4 text-gray-700 hover:text-gray-900 font-semibold transition-colors"
          >
            Already have an account? <span className="text-blue-600">Sign In</span>
          </Link>
        </div>

        {/* Stats */}
        <div className="flex flex-wrap justify-center gap-8 pt-12 text-center">
          <div>
            <div className="text-3xl font-bold text-blue-600">10K+</div>
            <div className="text-sm text-gray-600">Links Created</div>
          </div>
          <div>
            <div className="text-3xl font-bold text-purple-600">50K+</div>
            <div className="text-sm text-gray-600">Clicks Tracked</div>
          </div>
          <div>
            <div className="text-3xl font-bold text-pink-600">99.9%</div>
            <div className="text-sm text-gray-600">Uptime</div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Welcome;

