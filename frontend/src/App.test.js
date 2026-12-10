import { render, screen } from '@testing-library/react';
import App from './App.jsx';

test('renders the FEM navigation shell', () => {
  render(<App />);
  expect(screen.getByText(/fondo de empleados fem/i)).toBeInTheDocument();
  expect(screen.getByRole('link', { name: /firma otp/i })).toBeInTheDocument();
});
