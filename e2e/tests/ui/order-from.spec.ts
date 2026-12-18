import { test, expect } from '@playwright/test';

const STUDENT_ID = 'STUDENT_ID';

// Test 1: Valid order
test('Place a valid order', async ({ page }) => {

    await page.goto('/');

    await page.getByLabel('Customer ID')
        .fill(STUDENT_ID);

    await page.getByLabel('Quantity')
        .fill('4');

    await page.getByLabel('Unit price')
        .fill('30');

    await page.getByRole('button', {
        name: 'Place order'
    }).click();

    await expect(
        page.getByText('Order PAID - total 108', {
            exact: true
        })
    ).toBeVisible();
});

// Test 2: Invalid quantity
test('Reject an invalid quantity', async ({ page }) => {

    await page.goto('/');

    await page.getByLabel('Customer ID')
        .fill(STUDENT_ID);

    await page.getByLabel('Quantity')
        .fill('0');

    await page.getByLabel('Unit price')
        .fill('30');

    await page.getByRole('button', {
        name: 'Place order'
    }).click();

    await expect(
        page.getByText(
            'Request rejected: Quantity must be positive'
        )
    ).toBeVisible();
});