import { expect, test } from '@playwright/test';

test('visits the app root url and displays login form', async ({ page }) => {
  await page.goto('/');
  await expect(page.locator('#container')).toContainText('Iniciar sesión');
});
