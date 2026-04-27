import React from "react";
import { BrowserRouter, Routes, Route } from "react-router-dom";
import { Toaster, toast } from "sonner";
import Index from "./pages/Index";
import NotFound from "./pages/NotFound";

class ErrorBoundary extends React.Component<
  { children: React.ReactNode },
  { hasError: boolean }
> {
  state = { hasError: false };

  static getDerivedStateFromError() {
    return { hasError: true };
  }

  componentDidCatch(error: Error) {
    console.log(`[ErrorBoundary] caught:`, error);
    toast.error(`Something went wrong, please refresh the page`);
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="flex items-center justify-center h-screen">
          <div className="text-center p-8">
            <p className="text-muted-foreground text-lg">Something went wrong.</p>
            <button
              className="mt-4 px-6 py-2 rounded-xl"
              style={{ background: `var(--accent)`, color: `var(--accent-foreground)` }}
              onClick={() => {
                this.setState({ hasError: false });
                window.location.href = `/`;
              }}
            >
              Reload
            </button>
          </div>
        </div>
      );
    }
    return this.props.children;
  }
}

const App = () => (
  <BrowserRouter>
    <ErrorBoundary>
      <Routes>
        <Route path="/" element={<Index />} />
        <Route path="*" element={<NotFound />} />
      </Routes>
    </ErrorBoundary>
    <Toaster
      position="top-center"
      toastOptions={{ style: { background: `var(--card)`, color: `var(--foreground)`, border: `1px solid var(--border)` } }}
    />
  </BrowserRouter>
);

export default App;
