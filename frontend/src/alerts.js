import Swal from 'sweetalert2';
import 'sweetalert2/dist/sweetalert2.min.css';

export function showError(error) {
  const message = error instanceof Error ? error.message : String(error || 'Ocurrió un error inesperado.');
  return Swal.fire({
    icon: 'error',
    title: 'Error',
    text: message,
    confirmButtonText: 'Entendido',
  });
}

export function showSuccess(title, message) {
  return Swal.fire({
    icon: 'success',
    title,
    text: message,
    confirmButtonText: 'Aceptar',
  });
}

// NUEVO: Alerta para el Plan B de Twilio
export function showWarning(title, htmlContent) {
  return Swal.fire({
    icon: 'warning',
    title: title,
    html: htmlContent, // Usamos html para poder poner el código en negrita
    confirmButtonText: 'Entendido',
  });
}