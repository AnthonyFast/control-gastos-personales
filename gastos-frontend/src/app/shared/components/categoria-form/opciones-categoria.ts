export interface OpcionCategoria {
  valor: string;
  texto: string;
}

export const COLORES: OpcionCategoria[] = [
  { valor: '#2E7D32', texto: 'Verde' },
  { valor: '#00897B', texto: 'Turquesa' },
  { valor: '#00838F', texto: 'Cian' },
  { valor: '#1565C0', texto: 'Azul' },
  { valor: '#283593', texto: 'Azul marino' },
  { valor: '#6A1B9A', texto: 'Morado' },
  { valor: '#AD1457', texto: 'Fucsia' },
  { valor: '#C62828', texto: 'Rojo' },
  { valor: '#E65100', texto: 'Naranja' },
  { valor: '#8D6E63', texto: 'Café' },
  { valor: '#546E7A', texto: 'Gris' },
];

/** Nombres de Material Icons, la fuente que incluye el proyecto. */
export const ICONOS: OpcionCategoria[] = [
  { valor: 'label', texto: 'Etiqueta' },
  { valor: 'payments', texto: 'Dinero' },
  { valor: 'savings', texto: 'Ahorro' },
  { valor: 'storefront', texto: 'Tienda' },
  { valor: 'laptop', texto: 'Computadora' },
  { valor: 'work', texto: 'Trabajo' },
  { valor: 'restaurant', texto: 'Comida' },
  { valor: 'local_cafe', texto: 'Café' },
  { valor: 'shopping_cart', texto: 'Compras' },
  { valor: 'directions_bus', texto: 'Bus' },
  { valor: 'directions_car', texto: 'Auto' },
  { valor: 'home', texto: 'Casa' },
  { valor: 'bolt', texto: 'Luz' },
  { valor: 'phone_android', texto: 'Celular' },
  { valor: 'school', texto: 'Estudios' },
  { valor: 'medical_services', texto: 'Salud' },
  { valor: 'fitness_center', texto: 'Gimnasio' },
  { valor: 'sports_esports', texto: 'Juegos' },
  { valor: 'subscriptions', texto: 'Suscripciones' },
  { valor: 'flight', texto: 'Viajes' },
  { valor: 'pets', texto: 'Mascotas' },
  { valor: 'child_care', texto: 'Hijos' },
  { valor: 'card_giftcard', texto: 'Regalos' },
  { valor: 'checkroom', texto: 'Ropa' },
];
