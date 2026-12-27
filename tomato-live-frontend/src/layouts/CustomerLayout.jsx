
import { Outlet } from "react-router-dom";
import CustomerSupportChat from "../pages/customer/CustomerSupportChat";

export default function CustomerLayout() {
  return (
    <>
      <Outlet />
      <CustomerSupportChat />
    </>
  );
}
