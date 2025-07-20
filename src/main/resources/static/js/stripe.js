const stripe = Stripe('pk_test_51Rjx4CPD71JbeNnS1ws0f2Iq3s6yqxh5wW4zjwYOTEaGMMamPB7hK9N8iD4IaEdNyTlbdpcieFeJgoAf1ryVXjED00OQxOEI9o');
const paymentButton = document.querySelector('#paymentButton');

paymentButton.addEventListener('click', () => {
 stripe.redirectToCheckout({
   sessionId: sessionId
 })
});