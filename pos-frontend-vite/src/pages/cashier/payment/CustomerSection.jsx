import React from 'react'
import { useSelector } from 'react-redux';
import { selectSelectedCustomer } from '../../../Redux Toolkit/features/cart/cartSlice';
import { User, Gift } from 'lucide-react';
import { Card, CardContent } from '../../../components/ui/card';
import { Button } from '../../../components/ui/button';

const CustomerSection = ({setShowCustomerDialog}) => {
    const selectedCustomer = useSelector(selectSelectedCustomer);
  return (
         <div className="p-4 border-b">
        <h2 className="text-lg font-semibold mb-3 flex items-center">
          <User className="w-5 h-5 mr-2" />
          Customer
        </h2>
        {selectedCustomer ? (
          <Card className="border-green-200 bg-green-50 dark:bg-green-950 dark:border-green-800">
            <CardContent className="p-3">
              <h3 className="font-medium text-green-800 dark:text-green-200">
                {selectedCustomer.fullName || selectedCustomer.name}
              </h3>
              <p className="text-sm text-green-600 dark:text-green-300">
                {selectedCustomer.phone}
              </p>
              {selectedCustomer.loyaltyPoints !== undefined && selectedCustomer.loyaltyPoints !== null && (
                <div className="mt-2 p-2 bg-blue-100 dark:bg-blue-900 rounded flex items-center justify-between">
                  <div className="flex items-center">
                    <Gift className="w-4 h-4 mr-2 text-blue-600 dark:text-blue-400" />
                    <span className="text-sm font-semibold text-blue-700 dark:text-blue-300">
                      Loyalty Points
                    </span>
                  </div>
                  <span className="text-sm font-bold text-blue-700 dark:text-blue-300">
                    {selectedCustomer.loyaltyPoints.toFixed(0)}
                  </span>
                </div>
              )}
              <Button
                variant="outline"
                size="sm"
                className="mt-2 w-full"
                onClick={() => setShowCustomerDialog(true)}
              >
                Change Customer
              </Button>
            </CardContent>
          </Card>
        ) : (
          <Button
            variant="outline"
            className="w-full"
            onClick={() => setShowCustomerDialog(true)}
          >
            <User className="w-4 h-4 mr-2" />
            Select Customer
          </Button>
        )}
      </div>
  )
}

export default CustomerSection