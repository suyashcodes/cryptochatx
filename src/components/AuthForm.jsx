import React, { useState } from 'react';
import { 
  Shield, 
  User, 
  Mail, 
  Lock, 
  Eye, 
  EyeOff, 
  UserPlus, 
  LogIn,
  Key,
  CheckCircle,
  AlertCircle
} from 'lucide-react';

const AuthForm = ({ onAuthSuccess }) => {
  const [mode, setMode] = useState('login'); // 'login', 'register', 'quick'
  const [formData, setFormData] = useState({
    username: '',
    email: '',
    password: '',
    confirmPassword: ''
  });
  const [showPassword, setShowPassword] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsLoading(true);
    setError('');
    setSuccess('');

    try {
      // Import auth service dynamically to avoid circular dependencies
      const { authService } = await import('../services/auth');

      let result;

      if (mode === 'register') {
        if (formData.password !== formData.confirmPassword) {
          throw new Error('Passwords do not match');
        }
        if (formData.password.length < 6) {
          throw new Error('Password must be at least 6 characters');
        }
        
        result = await authService.register(
          formData.username,
          formData.email,
          formData.password
        );

        if (result.success) {
          setSuccess('Account created successfully! ' + 
                    (result.needsVerification ? 'Please check your email for verification.' : 'You can now start chatting.'));
          if (!result.needsVerification) {
            setTimeout(() => onAuthSuccess(result.user), 1500);
          }
        }
        
      } else if (mode === 'login') {
        result = await authService.login(formData.email, formData.password);
        
        if (result.success) {
          setSuccess('Login successful! Welcome back.');
          setTimeout(() => onAuthSuccess(result.user), 1000);
        }
        
      } else if (mode === 'quick') {
        if (!formData.username.trim()) {
          throw new Error('Username is required');
        }
        
        result = await authService.quickLogin(formData.username);
        
        if (result.success) {
          setSuccess('Quick login successful! Joining chat...');
          setTimeout(() => onAuthSuccess(result.user), 1000);
        }
      }

      if (!result.success) {
        throw new Error(result.error);
      }

    } catch (err) {
      setError(err.message);
    } finally {
      setIsLoading(false);
    }
  };

  const handleInputChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-purple-900 to-slate-900 flex items-center justify-center">
      <div className="bg-white/10 backdrop-blur-xl rounded-2xl border border-purple-500/20 p-8 max-w-md w-full mx-4">
        {/* Header */}
        <div className="text-center mb-6">
          <div className="p-3 bg-gradient-to-r from-purple-500 to-pink-500 rounded-lg inline-block mb-4">
            <Shield className="h-8 w-8 text-white" />
          </div>
          <h1 className="text-2xl font-bold text-white mb-2">Cryptochat X</h1>
          <p className="text-purple-300">Secure • Encrypted • Anonymous</p>
        </div>

        {/* Mode Selection */}
        <div className="flex mb-6 bg-white/5 rounded-xl p-1">
          <button
            onClick={() => setMode('quick')}
            className={`flex-1 px-3 py-2 rounded-lg text-sm font-medium transition-all ${
              mode === 'quick'
                ? 'bg-gradient-to-r from-green-500 to-emerald-500 text-white'
                : 'text-purple-300 hover:text-white'
            }`}
          >
            Quick Join
          </button>
          <button
            onClick={() => setMode('login')}
            className={`flex-1 px-3 py-2 rounded-lg text-sm font-medium transition-all ${
              mode === 'login'
                ? 'bg-gradient-to-r from-purple-500 to-pink-500 text-white'
                : 'text-purple-300 hover:text-white'
            }`}
          >
            Login
          </button>
          <button
            onClick={() => setMode('register')}
            className={`flex-1 px-3 py-2 rounded-lg text-sm font-medium transition-all ${
              mode === 'register'
                ? 'bg-gradient-to-r from-blue-500 to-cyan-500 text-white'
                : 'text-purple-300 hover:text-white'
            }`}
          >
            Register
          </button>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="space-y-4">
          {/* Username field */}
          {(mode === 'register' || mode === 'quick') && (
            <div>
              <label className="block text-purple-300 text-sm font-medium mb-2">
                <User className="h-4 w-4 inline mr-1" />
                Username
              </label>
              <input
                type="text"
                name="username"
                value={formData.username}
                onChange={handleInputChange}
                placeholder="Enter your username"
                className="w-full bg-white/10 border border-white/20 rounded-xl px-4 py-3 text-white placeholder-purple-300 focus:outline-none focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                required
              />
            </div>
          )}

          {/* Email field */}
          {(mode === 'register' || mode === 'login') && (
            <div>
              <label className="block text-purple-300 text-sm font-medium mb-2">
                <Mail className="h-4 w-4 inline mr-1" />
                Email
              </label>
              <input
                type="email"
                name="email"
                value={formData.email}
                onChange={handleInputChange}
                placeholder="Enter your email"
                className="w-full bg-white/10 border border-white/20 rounded-xl px-4 py-3 text-white placeholder-purple-300 focus:outline-none focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                required
              />
            </div>
          )}

          {/* Password field */}
          {(mode === 'register' || mode === 'login') && (
            <div>
              <label className="block text-purple-300 text-sm font-medium mb-2">
                <Lock className="h-4 w-4 inline mr-1" />
                Password
              </label>
              <div className="relative">
                <input
                  type={showPassword ? 'text' : 'password'}
                  name="password"
                  value={formData.password}
                  onChange={handleInputChange}
                  placeholder="Enter your password"
                  className="w-full bg-white/10 border border-white/20 rounded-xl px-4 py-3 pr-12 text-white placeholder-purple-300 focus:outline-none focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                  required
                />
                <button
                  type="button"
                  onClick={() => setShowPassword(!showPassword)}
                  className="absolute right-3 top-1/2 transform -translate-y-1/2 text-purple-300 hover:text-white"
                >
                  {showPassword ? <EyeOff className="h-5 w-5" /> : <Eye className="h-5 w-5" />}
                </button>
              </div>
            </div>
          )}

          {/* Confirm Password field */}
          {mode === 'register' && (
            <div>
              <label className="block text-purple-300 text-sm font-medium mb-2">
                <Lock className="h-4 w-4 inline mr-1" />
                Confirm Password
              </label>
              <input
                type={showPassword ? 'text' : 'password'}
                name="confirmPassword"
                value={formData.confirmPassword}
                onChange={handleInputChange}
                placeholder="Confirm your password"
                className="w-full bg-white/10 border border-white/20 rounded-xl px-4 py-3 text-white placeholder-purple-300 focus:outline-none focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                required
              />
            </div>
          )}

          {/* Error message */}
          {error && (
            <div className="bg-red-500/20 border border-red-500/30 rounded-xl p-3 flex items-start space-x-2">
              <AlertCircle className="h-5 w-5 text-red-400 flex-shrink-0 mt-0.5" />
              <span className="text-red-300 text-sm">{error}</span>
            </div>
          )}

          {/* Success message */}
          {success && (
            <div className="bg-green-500/20 border border-green-500/30 rounded-xl p-3 flex items-start space-x-2">
              <CheckCircle className="h-5 w-5 text-green-400 flex-shrink-0 mt-0.5" />
              <span className="text-green-300 text-sm">{success}</span>
            </div>
          )}

          {/* Submit button */}
          <button
            type="submit"
            disabled={isLoading}
            className={`w-full px-6 py-3 rounded-xl font-medium transition-all disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center space-x-2 ${
              mode === 'quick'
                ? 'bg-gradient-to-r from-green-500 to-emerald-500 hover:from-green-600 hover:to-emerald-600'
                : mode === 'login'
                ? 'bg-gradient-to-r from-purple-500 to-pink-500 hover:from-purple-600 hover:to-pink-600'
                : 'bg-gradient-to-r from-blue-500 to-cyan-500 hover:from-blue-600 hover:to-cyan-600'
            } text-white`}
          >
            {isLoading ? (
              <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-white"></div>
            ) : (
              <>
                {mode === 'quick' && <Key className="h-5 w-5" />}
                {mode === 'login' && <LogIn className="h-5 w-5" />}
                {mode === 'register' && <UserPlus className="h-5 w-5" />}
                <span>
                  {mode === 'quick' && 'Join Anonymously'}
                  {mode === 'login' && 'Sign In'}
                  {mode === 'register' && 'Create Account'}
                </span>
              </>
            )}
          </button>
        </form>

        {/* Mode descriptions */}
        <div className="mt-6 text-center">
          {mode === 'quick' && (
            <p className="text-purple-300 text-sm">
              🚀 Quick anonymous join - No email required, temporary account
            </p>
          )}
          {mode === 'login' && (
            <p className="text-purple-300 text-sm">
              🔐 Sign in to your secure account with full encryption
            </p>
          )}
          {mode === 'register' && (
            <p className="text-purple-300 text-sm">
              🛡️ Create account with AES-256 encryption keys auto-generated
            </p>
          )}
        </div>

        {/* Features */}
        <div className="mt-6 border-t border-white/10 pt-4">
          <div className="grid grid-cols-3 gap-4 text-center">
            <div>
              <Shield className="h-6 w-6 text-purple-400 mx-auto mb-1" />
              <p className="text-xs text-purple-300">AES-256</p>
            </div>
            <div>
              <Eye className="h-6 w-6 text-purple-400 mx-auto mb-1" />
              <p className="text-xs text-purple-300">Steganography</p>
            </div>
            <div>
              <Key className="h-6 w-6 text-purple-400 mx-auto mb-1" />
              <p className="text-xs text-purple-300">Zero-Knowledge</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AuthForm;
