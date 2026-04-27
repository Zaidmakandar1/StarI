import { useState } from 'react';
import { Eye, EyeOff, Glasses } from 'lucide-react';
import { loginUser } from '../store/appStore';
import { toast } from 'sonner';

export default function AuthPage() {
  const [isLogin, setIsLogin] = useState(true);
  const [email, setEmail] = useState(``);
  const [password, setPassword] = useState(``);
  const [name, setName] = useState(``);
  const [showPassword, setShowPassword] = useState(false);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!email || !password) {
      toast.error(`Please fill in all fields`);
      return;
    }
    console.log(`Auth submit:`, { email, isLogin });
    if (email.toLowerCase().includes(`admin`)) {
      loginUser(true);
      toast.success(`Welcome, Admin!`);
    } else {
      loginUser(false);
      toast.success(`Welcome back!`);
    }
  };

  const handleDemoLogin = (admin = false) => {
    loginUser(admin);
    toast.success(admin ? `Logged in as Admin` : `Logged in as User`);
  };

  return (
    <div
      data-cmp="AuthPage"
      className="flex flex-col min-h-screen items-center justify-center px-6"
      style={{ background: `var(--background)` }}
    >
      {/* Logo */}
      <div className="flex flex-col items-center mb-10">
        <div className="w-16 h-16 rounded-2xl flex items-center justify-center mb-4"
          style={{ background: `var(--accent)` }}>
          <Glasses size={32} style={{ color: `var(--primary)` }} />
        </div>
        <h1 className="text-2xl font-bold text-foreground tracking-tight">OptiStore</h1>
        <p className="text-muted-foreground text-sm mt-1">Your vision, our priority</p>
      </div>

      {/* Tabs */}
      <div className="flex w-full rounded-xl p-1 mb-6" style={{ background: `var(--card)` }}>
        <button
          onClick={() => setIsLogin(true)}
          className="flex-1 py-2.5 rounded-lg text-sm font-medium transition-colors duration-150"
          style={{
            background: isLogin ? `var(--primary)` : `transparent`,
            color: isLogin ? `var(--primary-foreground)` : `var(--muted-foreground)`,
          }}
        >
          Sign In
        </button>
        <button
          onClick={() => setIsLogin(false)}
          className="flex-1 py-2.5 rounded-lg text-sm font-medium transition-colors duration-150"
          style={{
            background: !isLogin ? `var(--primary)` : `transparent`,
            color: !isLogin ? `var(--primary-foreground)` : `var(--muted-foreground)`,
          }}
        >
          Register
        </button>
      </div>

      {/* Form */}
      <form onSubmit={handleSubmit} className="w-full flex flex-col gap-4">
        {!isLogin && (
          <div>
            <label className="text-xs text-muted-foreground mb-1.5 block">Full Name</label>
            <input
              type="text"
              placeholder="Your full name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              className="w-full px-4 py-3 rounded-xl text-sm text-foreground placeholder-muted-foreground border border-border outline-none focus:border-primary transition-colors"
              style={{ background: `var(--input)` }}
            />
          </div>
        )}
        <div>
          <label className="text-xs text-muted-foreground mb-1.5 block">Email</label>
          <input
            type="email"
            placeholder="you@email.com"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className="w-full px-4 py-3 rounded-xl text-sm text-foreground placeholder-muted-foreground border border-border outline-none focus:border-primary transition-colors"
            style={{ background: `var(--input)` }}
          />
        </div>
        <div>
          <label className="text-xs text-muted-foreground mb-1.5 block">Password</label>
          <div className="relative">
            <input
              type={showPassword ? `text` : `password`}
              placeholder="••••••••"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="w-full px-4 py-3 pr-12 rounded-xl text-sm text-foreground placeholder-muted-foreground border border-border outline-none focus:border-primary transition-colors"
              style={{ background: `var(--input)` }}
            />
            <button
              type="button"
              onClick={() => setShowPassword(!showPassword)}
              className="absolute right-4 top-1/2 -translate-y-1/2 text-muted-foreground"
            >
              {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
            </button>
          </div>
        </div>

        {isLogin && (
          <button type="button" className="text-xs self-end" style={{ color: `var(--primary)` }}>
            Forgot password?
          </button>
        )}

        <button
          type="submit"
          className="w-full py-3.5 rounded-xl text-sm font-semibold text-primary-foreground mt-2 transition-opacity hover:opacity-90 active:opacity-80"
          style={{ background: `var(--primary)` }}
        >
          {isLogin ? `Sign In` : `Create Account`}
        </button>
      </form>

      {/* Divider */}
      <div className="flex items-center w-full gap-3 my-5">
        <div className="flex-1 h-px" style={{ background: `var(--border)` }} />
        <span className="text-xs text-muted-foreground">or</span>
        <div className="flex-1 h-px" style={{ background: `var(--border)` }} />
      </div>

      {/* Demo buttons */}
      <div className="w-full flex gap-3">
        <button
          onClick={() => handleDemoLogin(false)}
          className="flex-1 py-3 rounded-xl text-sm font-medium border border-border text-foreground transition-colors hover:border-primary"
          style={{ background: `var(--card)` }}
        >
          Demo User
        </button>
        <button
          onClick={() => handleDemoLogin(true)}
          className="flex-1 py-3 rounded-xl text-sm font-medium border border-primary/50 transition-colors"
          style={{ background: `var(--accent)`, color: `var(--accent-foreground)` }}
        >
          Demo Admin
        </button>
      </div>
    </div>
  );
}
